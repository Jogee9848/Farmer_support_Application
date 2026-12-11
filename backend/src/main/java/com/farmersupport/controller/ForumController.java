package com.farmersupport.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/forum")
public class ForumController {

    private final JdbcTemplate jdbcTemplate;

    public ForumController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @GetMapping("/posts")
    public ResponseEntity<Map<String, Object>> getPosts(@RequestParam(required = false) String category) {
        String sql = "SELECT p.*, f.full_name FROM forum_posts p JOIN farmers f ON p.farmer_id = f.farmer_id" +
                     (category != null ? " WHERE p.category = ?" : "") + " ORDER BY p.created_at DESC LIMIT 100";
        var results = category != null
                ? jdbcTemplate.queryForList(sql, category)
                : jdbcTemplate.queryForList(sql);
        return ResponseEntity.ok(ok(results, "Posts fetched"));
    }

    @PostMapping("/posts")
    public ResponseEntity<Map<String, Object>> createPost(@RequestBody Map<String, Object> body) {
        jdbcTemplate.update(
            "INSERT INTO forum_posts (farmer_id, title, content, category) VALUES (?, ?, ?, ?)",
            body.get("farmerId"), body.get("title"), body.get("content"),
            body.getOrDefault("category", "General"));
        return ResponseEntity.ok(ok(null, "Post created"));
    }

    @PostMapping("/replies")
    public ResponseEntity<Map<String, Object>> createReply(@RequestBody Map<String, Object> body) {
        jdbcTemplate.update(
            "INSERT INTO forum_replies (post_id, farmer_id, reply_text) VALUES (?, ?, ?)",
            body.get("postId"), body.get("farmerId"), body.get("replyText"));
        return ResponseEntity.ok(ok(null, "Reply added"));
    }

    private Map<String, Object> ok(Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", true);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
