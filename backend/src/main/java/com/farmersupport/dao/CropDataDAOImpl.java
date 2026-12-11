package com.farmersupport.dao;

import com.farmersupport.model.CropData;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;

@Repository
public class CropDataDAOImpl implements CropDataDAO {

    private final JdbcTemplate jdbcTemplate;

    public CropDataDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long save(CropData c) {
        String sql = "INSERT INTO crop_data (farmer_id, crop_type, acreage, season, expected_yield_kg, sowing_date) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, c.getFarmerId());
            ps.setString(2, c.getCropType());
            ps.setBigDecimal(3, c.getAcreage());
            ps.setString(4, c.getSeason());
            ps.setBigDecimal(5, c.getExpectedYieldKg());
            ps.setDate(6, c.getSowingDate() != null ? java.sql.Date.valueOf(c.getSowingDate()) : null);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Override
    public List<CropData> findByFarmerId(Long farmerId) {
        return jdbcTemplate.query(
            "SELECT * FROM crop_data WHERE farmer_id = ? ORDER BY created_at DESC",
            (rs, rowNum) -> {
                CropData c = new CropData();
                c.setCropId(rs.getLong("crop_id"));
                c.setFarmerId(rs.getLong("farmer_id"));
                c.setCropType(rs.getString("crop_type"));
                c.setAcreage(rs.getBigDecimal("acreage"));
                c.setSeason(rs.getString("season"));
                c.setExpectedYieldKg(rs.getBigDecimal("expected_yield_kg"));
                c.setActualYieldKg(rs.getBigDecimal("actual_yield_kg"));
                return c;
            }, farmerId);
    }
}
