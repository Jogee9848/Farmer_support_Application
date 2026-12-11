package com.farmersupport.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

@Repository
public class MarketplaceDAO {

    private final JdbcTemplate jdbcTemplate;

    public MarketplaceDAO(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Long createListing(Long farmerId, String cropType, BigDecimal quantityKg,
                               BigDecimal expectedPrice, String saleType) {
        String sql = "INSERT INTO marketplace (farmer_id, crop_type, quantity_kg, expected_price, sale_type, status) " +
                     "VALUES (?, ?, ?, ?, ?, 'LISTED')";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, farmerId);
            ps.setString(2, cropType);
            ps.setBigDecimal(3, quantityKg);
            ps.setBigDecimal(4, expectedPrice);
            ps.setString(5, saleType);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public Long sellDirectToGovernment(Long farmerId, String cropType, BigDecimal quantityKg,
                                        BigDecimal mspPrice, String procurementCenter) {
        String sql = "INSERT INTO marketplace " +
                     "(farmer_id, crop_type, quantity_kg, expected_price, msp_price, sale_type, buyer_type, status, procurement_center, sold_at) " +
                     "VALUES (?, ?, ?, ?, ?, 'GOVT_MSP', 'GOVERNMENT', 'SOLD', ?, NOW())";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, farmerId);
            ps.setString(2, cropType);
            ps.setBigDecimal(3, quantityKg);
            ps.setBigDecimal(4, mspPrice);
            ps.setBigDecimal(5, mspPrice);
            ps.setString(6, procurementCenter);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    public void markSold(Long listingId, Long buyerId, String buyerType) {
        jdbcTemplate.update(
            "UPDATE marketplace SET buyer_id = ?, buyer_type = ?, status = 'SOLD', sold_at = NOW() WHERE listing_id = ?",
            buyerId, buyerType, listingId);
    }

    public List<Map<String, Object>> findListings(String status, String saleType) {
        StringBuilder sql = new StringBuilder("SELECT * FROM marketplace WHERE 1=1");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (status != null && !status.isEmpty()) { sql.append(" AND status = ?"); params.add(status); }
        if (saleType != null && !saleType.isEmpty()) { sql.append(" AND sale_type = ?"); params.add(saleType); }
        sql.append(" ORDER BY listed_at DESC");
        return jdbcTemplate.queryForList(sql.toString(), params.toArray());
    }
}
