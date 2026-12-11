package com.farmersupport.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/store")
public class StoreController {

    private final JdbcTemplate jdbcTemplate;

    public StoreController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/products")
    public ResponseEntity<Map<String, Object>> products(@RequestParam(required = false) String category) {
        String sql = "SELECT * FROM govt_store" + (category != null && !category.isEmpty() ? " WHERE category = ?" : "") + " ORDER BY product_name";
        var results = (category != null && !category.isEmpty()) ? jdbcTemplate.queryForList(sql, category) : jdbcTemplate.queryForList(sql);
        return ResponseEntity.ok(ok(results, "Products fetched"));
    }

    @PostMapping("/order")
    public ResponseEntity<Map<String, Object>> order(@RequestBody Map<String, Object> body) {
        Long farmerId = Long.valueOf(body.get("farmerId").toString());
        Long productId = Long.valueOf(body.get("productId").toString());
        BigDecimal quantity = new BigDecimal(body.get("quantity").toString());
        String address = (String) body.get("deliveryAddress");

        BigDecimal pricePerUnit = jdbcTemplate.queryForObject(
            "SELECT price_per_unit FROM govt_store WHERE product_id = ?", BigDecimal.class, productId);
        BigDecimal total = pricePerUnit.multiply(quantity);

        jdbcTemplate.update(
            "INSERT INTO orders (farmer_id, product_id, quantity, total_amount, delivery_address) VALUES (?, ?, ?, ?, ?)",
            farmerId, productId, quantity, total, address);

        return ResponseEntity.ok(ok(Map.of("totalAmount", total), "Order placed successfully"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
