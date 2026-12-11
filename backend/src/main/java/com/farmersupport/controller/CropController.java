package com.farmersupport.controller;

import com.farmersupport.dao.CropYieldDAO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/crop")
public class CropController {

    private final CropYieldDAO cropYieldDAO;
    private static final BigDecimal FALLBACK_YIELD_PER_ACRE = new BigDecimal("2000");

    public CropController(CropYieldDAO cropYieldDAO) {
        this.cropYieldDAO = cropYieldDAO;
    }

    @PostMapping("/calculate")
    public ResponseEntity<Map<String, Object>> calculate(@RequestBody Map<String, Object> body) {
        BigDecimal acreage = new BigDecimal(body.get("acreage").toString());
        String cropName = (String) body.getOrDefault("cropType", "Paddy");
        String soilType = (String) body.getOrDefault("soilType", "alluvial");
        String season = (String) body.getOrDefault("season", "kharif");

        Optional<Map<String, Object>> match = cropYieldDAO.findYield(cropName, season.toLowerCase(), soilType.toLowerCase());

        BigDecimal yieldPerAcre;
        boolean usedFallback = false;
        if (match.isPresent()) {
            yieldPerAcre = (BigDecimal) match.get().get("yield_per_acre_kg");
        } else {
            yieldPerAcre = FALLBACK_YIELD_PER_ACRE;
            usedFallback = true;
        }

        BigDecimal estimatedYieldKg = acreage.multiply(yieldPerAcre).setScale(2, RoundingMode.HALF_UP);
        BigDecimal estimatedBags = estimatedYieldKg.divide(new BigDecimal("75"), 1, RoundingMode.HALF_UP);

        Map<String, Object> data = new HashMap<>();
        data.put("cropType", cropName);
        data.put("acreage", acreage);
        data.put("soilType", soilType);
        data.put("season", season);
        data.put("yieldPerAcreKg", yieldPerAcre);
        data.put("estimatedYieldKg", estimatedYieldKg);
        data.put("estimatedBags75kg", estimatedBags);
        data.put("usedFallbackEstimate", usedFallback);

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("data", data);
        resp.put("message", usedFallback
            ? "No exact match for that crop/soil/season combo - showing a general estimate"
            : "Yield calculated");
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/list")
    public ResponseEntity<Map<String, Object>> listCrops() {
        List<String> crops = cropYieldDAO.listCropNames();
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("data", crops);
        resp.put("message", "Crop list fetched");
        return ResponseEntity.ok(resp);
    }

    @GetMapping("/recommend")
    public ResponseEntity<Map<String, Object>> recommend(
            @RequestParam String season,
            @RequestParam(required = false, defaultValue = "MEDIUM") String rainfallLevel) {

        List<Map<String, Object>> recommendations = cropYieldDAO.recommendForSeason(season.toLowerCase(), rainfallLevel);

        Map<String, Object> data = new HashMap<>();
        data.put("season", season);
        data.put("rainfallLevel", rainfallLevel);
        data.put("recommendations", recommendations);

        String note;
        String levelUpper = rainfallLevel.toUpperCase();
        if (levelUpper.equals("LOW")) {
            note = "Rainfall this season is expected to be lower than usual - crops needing less water are ranked first.";
        } else if (levelUpper.equals("HIGH")) {
            note = "Rainfall this season is expected to be higher than usual - water-loving crops are ranked first.";
        } else {
            note = "Crops for this season, ordered by typical water requirement.";
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("success", true);
        resp.put("data", data);
        resp.put("message", note);
        return ResponseEntity.ok(resp);
    }
}
