package com.farmersupport.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Repository
public class CropYieldDAO {

    private final JdbcTemplate jdbcTemplate;

    public CropYieldDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<Map<String, Object>> findYield(String cropName, String season, String soilType) {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
            "SELECT * FROM crop_yield WHERE crop_name = ? AND season = ? AND soil_type = ?",
            cropName, season, soilType);
        return rows.isEmpty() ? Optional.empty() : Optional.of(rows.get(0));
    }

    public List<String> listCropNames() {
        return jdbcTemplate.queryForList("SELECT DISTINCT crop_name FROM crop_yield ORDER BY crop_name", String.class);
    }

    public List<Map<String, Object>> recommendForSeason(String season, String rainfallLevel) {
        String order = "ASC";
        if ("HIGH".equalsIgnoreCase(rainfallLevel)) {
            order = "DESC";
        }
        String sql = "SELECT crop_name, soil_type, avg_rainfall_needed, yield_per_acre_kg " +
                     "FROM crop_yield WHERE season = ? ORDER BY avg_rainfall_needed " + order;
        return jdbcTemplate.queryForList(sql, season);
    }
}
