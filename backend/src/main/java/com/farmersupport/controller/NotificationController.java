package com.farmersupport.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final JdbcTemplate jdbcTemplate;

    public NotificationController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> send(@RequestBody Map<String, Object> body) {
        Object farmerId = body.get("farmerId");
        String channel = (String) body.getOrDefault("channel", "BOTH");
        String title = (String) body.get("title");
        String message = (String) body.get("message");

        jdbcTemplate.update(
            "INSERT INTO notifications (farmer_id, channel, title, message, status) VALUES (?, ?, ?, ?, 'QUEUED')",
            farmerId, channel, title, message);

        return ResponseEntity.ok(ok(null, "Notification queued for delivery via " + channel));
    }

    @GetMapping("/my")
    public ResponseEntity<Map<String, Object>> myNotifications(@RequestParam Long farmerId) {
        var notifications = jdbcTemplate.queryForList(
            "SELECT * FROM notifications WHERE farmer_id = ? ORDER BY created_at DESC LIMIT 50", farmerId);
        return ResponseEntity.ok(ok(notifications, "Notifications fetched"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
