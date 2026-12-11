package com.farmersupport.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/report")
public class DisasterController {

    private final JdbcTemplate jdbcTemplate;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public DisasterController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping(value = "/damage", consumes = "multipart/form-data")
    public ResponseEntity<Map<String, Object>> reportDamage(
            @RequestParam Long farmerId,
            @RequestParam String disasterType,
            @RequestParam(required = false) String cropType,
            @RequestParam(required = false) BigDecimal acresAffected,
            @RequestParam(required = false) BigDecimal quantityLostKg,
            @RequestParam(required = false) String aadhaarNumber,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String description,
            @RequestParam double latitude,
            @RequestParam double longitude,
            @RequestParam(required = false) MultipartFile photo) {
        try {
            String photoUrl = null;
            if (photo != null && !photo.isEmpty()) {
                Files.createDirectories(Paths.get(uploadDir));
                String filename = UUID.randomUUID() + "_" + photo.getOriginalFilename();
                Path filepath = Paths.get(uploadDir, filename);
                Files.write(filepath, photo.getBytes());
                photoUrl = "/uploads/disaster-reports/" + filename;
            }

            jdbcTemplate.update(
                "INSERT INTO disaster_reports " +
                "(farmer_id, disaster_type, crop_type, acres_affected, quantity_lost_kg, " +
                "description, photo_url, aadhaar_number, phone_number, latitude, longitude) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                farmerId, disasterType, cropType, acresAffected, quantityLostKg,
                description, photoUrl, aadhaarNumber, phoneNumber, latitude, longitude);

            return ResponseEntity.ok(ok(Map.of("photoUrl", photoUrl == null ? "" : photoUrl),
                "Damage report submitted. A government officer will review it and you'll be notified here once compensation is processed."));
        } catch (IOException e) {
            return ResponseEntity.status(500).body(ok(null, "File upload failed: " + e.getMessage()));
        }
    }

    @GetMapping("/my-reports")
    public ResponseEntity<Map<String, Object>> myReports(@RequestParam Long farmerId) {
        List<Map<String, Object>> reports = jdbcTemplate.queryForList(
            "SELECT * FROM disaster_reports WHERE farmer_id = ? ORDER BY reported_at DESC", farmerId);
        return ResponseEntity.ok(ok(reports, "Reports fetched"));
    }

    @PostMapping("/review")
    public ResponseEntity<Map<String, Object>> review(@RequestBody Map<String, Object> body) {
        Long reportId = Long.valueOf(body.get("reportId").toString());
        boolean approve = Boolean.parseBoolean(body.get("approve").toString());

        if (!approve) {
            jdbcTemplate.update(
                "UPDATE disaster_reports SET status = 'REJECTED', reviewed_at = NOW() WHERE report_id = ?",
                reportId);
            return ResponseEntity.ok(ok(Map.of("reportId", reportId, "status", "REJECTED"), "Report rejected"));
        }

        BigDecimal compensationAmount = new BigDecimal(body.get("compensationAmount").toString());

        jdbcTemplate.update(
            "UPDATE disaster_reports SET status = 'COMPENSATED', compensation_amount = ?, reviewed_at = NOW() WHERE report_id = ?",
            compensationAmount, reportId);

        Long farmerId = jdbcTemplate.queryForObject(
            "SELECT farmer_id FROM disaster_reports WHERE report_id = ?", Long.class, reportId);

        String message = String.format(
            "Good news! Your crop damage report #%d has been verified. Rs.%s has been credited to your account as compensation.",
            reportId, compensationAmount.toPlainString());

        jdbcTemplate.update(
            "INSERT INTO notifications (farmer_id, channel, title, message, status) VALUES (?, 'BOTH', 'Compensation Credited', ?, 'QUEUED')",
            farmerId, message);

        Map<String, Object> data = new HashMap<>();
        data.put("reportId", reportId);
        data.put("status", "COMPENSATED");
        data.put("compensationAmount", compensationAmount);
        return ResponseEntity.ok(ok(data, "Compensation approved and farmer notified"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
