package com.farmersupport.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    @Value("${app.weather.api-key}")
    private String weatherApiKey;

    private final RestTemplate restTemplate = new RestTemplate();

    @GetMapping("/forecast")
    public ResponseEntity<Map<String, Object>> forecast(@RequestParam double lat, @RequestParam double lng) {
        Map<String, Object> data = new HashMap<>();
        data.put("location", Map.of("lat", lat, "lng", lng));
        data.put("forecast", java.util.List.of(
            day("Mon", 32, 24, "Sunny", 5),
            day("Tue", 31, 23, "Partly Cloudy", 10),
            day("Wed", 29, 22, "Rain", 70),
            day("Thu", 28, 21, "Thunderstorm", 85),
            day("Fri", 30, 23, "Cloudy", 20),
            day("Sat", 33, 25, "Sunny", 0),
            day("Sun", 32, 24, "Sunny", 5)
        ));
        return ResponseEntity.ok(response(true, data, "7-day forecast (connect app.weather.api-key for live data)"));
    }

    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> alerts(
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lng,
            @RequestParam(required = false) String region) {
        Map<String, Object> data = new HashMap<>();
        data.put("alerts", java.util.List.of(
            Map.of("type", "RAIN", "severity", "HIGH",
                   "message", "Heavy rainfall expected in next 48 hours. Delay pesticide spraying.")
        ));
        return ResponseEntity.ok(response(true, data, "Active alerts fetched"));
    }

    private Map<String, Object> day(String day, int maxTemp, int minTemp, String condition, int rainChance) {
        Map<String, Object> d = new HashMap<>();
        d.put("day", day);
        d.put("maxTempC", maxTemp);
        d.put("minTempC", minTemp);
        d.put("condition", condition);
        d.put("rainChancePercent", rainChance);
        return d;
    }

    private Map<String, Object> response(boolean success, Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
