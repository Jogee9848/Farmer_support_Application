package com.farmersupport.dao;

import com.farmersupport.model.Farmer;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Optional;

@Repository
public class FarmerDAOImpl implements FarmerDAO {

    private final JdbcTemplate jdbcTemplate;

    public FarmerDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String INSERT_SQL =
        "INSERT INTO farmers (full_name, phone_number, aadhaar_number, password_hash, village, " +
        "district, state, pincode, latitude, longitude, preferred_lang) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    @Override
    public Long register(Farmer f) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, f.getFullName());
            ps.setString(2, f.getPhoneNumber());
            ps.setString(3, f.getAadhaarNumber());
            ps.setString(4, f.getPasswordHash());
            ps.setString(5, f.getVillage());
            ps.setString(6, f.getDistrict());
            ps.setString(7, f.getState());
            ps.setString(8, f.getPincode());
            ps.setBigDecimal(9, f.getLatitude());
            ps.setBigDecimal(10, f.getLongitude());
            ps.setString(11, f.getPreferredLang() != null ? f.getPreferredLang() : "en");
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Override
    public Optional<Farmer> findByPhone(String phoneNumber) {
        try {
            Farmer f = jdbcTemplate.queryForObject(
                "SELECT * FROM farmers WHERE phone_number = ?",
                this::mapRow, phoneNumber);
            return Optional.ofNullable(f);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public Optional<Farmer> findById(Long farmerId) {
        try {
            Farmer f = jdbcTemplate.queryForObject(
                "SELECT * FROM farmers WHERE farmer_id = ?",
                this::mapRow, farmerId);
            return Optional.ofNullable(f);
        } catch (EmptyResultDataAccessException e) {
            return Optional.empty();
        }
    }

    @Override
    public boolean existsByAadhaar(String aadhaarNumber) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM farmers WHERE aadhaar_number = ?", Integer.class, aadhaarNumber);
        return count != null && count > 0;
    }

    @Override
    public boolean existsByPhone(String phoneNumber) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM farmers WHERE phone_number = ?", Integer.class, phoneNumber);
        return count != null && count > 0;
    }

    @Override
    public void updateLocation(Long farmerId, double lat, double lng) {
        jdbcTemplate.update(
            "UPDATE farmers SET latitude = ?, longitude = ? WHERE farmer_id = ?",
            lat, lng, farmerId);
    }

    private Farmer mapRow(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        Farmer f = new Farmer();
        f.setFarmerId(rs.getLong("farmer_id"));
        f.setFullName(rs.getString("full_name"));
        f.setPhoneNumber(rs.getString("phone_number"));
        f.setAadhaarNumber(rs.getString("aadhaar_number"));
        f.setPasswordHash(rs.getString("password_hash"));
        f.setVillage(rs.getString("village"));
        f.setDistrict(rs.getString("district"));
        f.setState(rs.getString("state"));
        f.setPincode(rs.getString("pincode"));
        f.setLatitude(rs.getBigDecimal("latitude"));
        f.setLongitude(rs.getBigDecimal("longitude"));
        f.setPreferredLang(rs.getString("preferred_lang"));
        f.setLandAcreage(rs.getBigDecimal("land_acreage"));
        return f;
    }
}
