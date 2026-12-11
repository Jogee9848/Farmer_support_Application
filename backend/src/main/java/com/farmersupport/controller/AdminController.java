package com.farmersupport.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final JdbcTemplate jdbcTemplate;

    public AdminController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();

        Integer totalFarmers = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM farmers", Integer.class);

        Integer totalSoldToGovtCount = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM marketplace WHERE sale_type = 'GOVT_MSP' AND status = 'SOLD'", Integer.class);

        BigDecimal totalQuantitySoldToGovtKg = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(quantity_kg), 0) FROM marketplace WHERE sale_type = 'GOVT_MSP' AND status = 'SOLD'",
            BigDecimal.class);

        BigDecimal totalGovtPayoutAmount = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(quantity_kg * msp_price), 0) FROM marketplace WHERE sale_type = 'GOVT_MSP' AND status = 'SOLD'",
            BigDecimal.class);

        Integer totalOpenMarketListings = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM marketplace WHERE sale_type = 'OPEN_MARKET'", Integer.class);

        Integer totalOrdersFromGovtStore = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM orders", Integer.class);

        BigDecimal totalQuantityPurchasedFromGovtStore = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(quantity), 0) FROM orders", BigDecimal.class);

        BigDecimal totalSpentAtGovtStore = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(total_amount), 0) FROM orders", BigDecimal.class);

        Integer totalDisasterReports = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM disaster_reports", Integer.class);

        BigDecimal totalCompensationPaid = jdbcTemplate.queryForObject(
            "SELECT COALESCE(SUM(compensation_amount), 0) FROM disaster_reports WHERE status = 'COMPENSATED'",
            BigDecimal.class);

        data.put("totalRegisteredFarmers", totalFarmers);
        data.put("totalSoldToGovtCount", totalSoldToGovtCount);
        data.put("totalQuantitySoldToGovtKg", totalQuantitySoldToGovtKg);
        data.put("totalGovtPayoutAmount", totalGovtPayoutAmount);
        data.put("totalOpenMarketListings", totalOpenMarketListings);
        data.put("totalOrdersFromGovtStore", totalOrdersFromGovtStore);
        data.put("totalQuantityPurchasedFromGovtStore", totalQuantityPurchasedFromGovtStore);
        data.put("totalSpentAtGovtStore", totalSpentAtGovtStore);
        data.put("totalDisasterReports", totalDisasterReports);
        data.put("totalCompensationPaid", totalCompensationPaid);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("data", data);
        resp.put("message", "Platform stats fetched");
        return ResponseEntity.ok(resp);
    }
}
