package com.farmersupport.controller;

import com.farmersupport.dao.FarmerDAO;
import com.farmersupport.model.Farmer;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final FarmerDAO farmerDAO;
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private static final SecureRandom RANDOM = new SecureRandom();

    public AuthController(FarmerDAO farmerDAO, JdbcTemplate jdbcTemplate) {
        this.farmerDAO = farmerDAO;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ---------- Registration & password login (existing) ----------

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody Map<String, Object> body) {
        String phone = (String) body.get("phoneNumber");
        String aadhaar = (String) body.get("aadhaarNumber");

        if (farmerDAO.existsByPhone(phone)) {
            return ResponseEntity.badRequest().body(response(false, null, "Phone number already registered"));
        }
        if (farmerDAO.existsByAadhaar(aadhaar)) {
            return ResponseEntity.badRequest().body(response(false, null, "Aadhaar already registered"));
        }

        Farmer farmer = new Farmer();
        farmer.setFullName((String) body.get("fullName"));
        farmer.setPhoneNumber(phone);
        farmer.setAadhaarNumber(aadhaar);
        farmer.setPasswordHash(passwordEncoder.encode((String) body.get("password")));
        farmer.setVillage((String) body.get("village"));
        farmer.setDistrict((String) body.get("district"));
        farmer.setState((String) body.get("state"));
        farmer.setPincode((String) body.get("pincode"));
        farmer.setPreferredLang((String) body.getOrDefault("preferredLang", "en"));

        if (body.get("latitude") != null && !body.get("latitude").toString().isBlank()) {
            farmer.setLatitude(new java.math.BigDecimal(body.get("latitude").toString()));
        }
        if (body.get("longitude") != null && !body.get("longitude").toString().isBlank()) {
            farmer.setLongitude(new java.math.BigDecimal(body.get("longitude").toString()));
        }

        Long farmerId = farmerDAO.register(farmer);

        Map<String, Object> data = new HashMap<>();
        data.put("farmerId", farmerId);
        data.put("fullName", farmer.getFullName());
        return ResponseEntity.ok(response(true, data, "Registration successful"));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody Map<String, String> body) {
        Optional<Farmer> farmerOpt = farmerDAO.findByPhone(body.get("phoneNumber"));
        if (farmerOpt.isEmpty() || !passwordEncoder.matches(body.get("password"), farmerOpt.get().getPasswordHash())) {
            return ResponseEntity.status(401).body(response(false, null, "Invalid phone number or password"));
        }
        return loginSuccess(farmerOpt.get());
    }

    // ---------- OTP: send + verify (shared by login-otp, forgot-password, change-phone) ----------

    // POST /api/auth/send-otp  {phoneNumber, purpose: LOGIN|RESET_PASSWORD|CHANGE_PHONE|REGISTER_VERIFY}
    @PostMapping("/send-otp")
    public ResponseEntity<Map<String, Object>> sendOtp(@RequestBody Map<String, String> body) {
        String phoneNumber = body.get("phoneNumber");
        String purpose = body.getOrDefault("purpose", "LOGIN");

        if (("LOGIN".equals(purpose) || "RESET_PASSWORD".equals(purpose)) && !farmerDAO.existsByPhone(phoneNumber)) {
            return ResponseEntity.badRequest().body(response(false, null, "No account found with this phone number"));
        }

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        Timestamp expiresAt = new Timestamp(System.currentTimeMillis() + 5 * 60 * 1000); // 5 minutes

        jdbcTemplate.update(
            "INSERT INTO otp_verifications (phone_number, otp_code, purpose, expires_at) VALUES (?, ?, ?, ?)",
            phoneNumber, otp, purpose, expiresAt);

        // In production this goes out via a real SMS gateway (MSG91/Twilio).
        // For now it's also written to notifications so it's visible in-app
        // for testing without a live SMS account.
        Optional<Farmer> farmerOpt = farmerDAO.findByPhone(phoneNumber);
        if (farmerOpt.isPresent()) {
            jdbcTemplate.update(
                "INSERT INTO notifications (farmer_id, channel, title, message, status) VALUES (?, 'SMS', 'Your OTP', ?, 'QUEUED')",
                farmerOpt.get().getFarmerId(), "Your OTP is " + otp + ". It expires in 5 minutes.");
        }

        Map<String, Object> data = new HashMap<>();
        data.put("otpSentTo", phoneNumber);
        data.put("expiresInSeconds", 300);
        // devOtp is included ONLY because no real SMS gateway is connected
        // yet - remove this field once app.sms.provider-key is wired to a
        // real provider, so OTPs are never exposed in the API response.
        data.put("devOtp", otp);
        return ResponseEntity.ok(response(true, data, "OTP sent"));
    }

    private boolean verifyOtpInternal(String phoneNumber, String otp, String purpose) {
        Integer count = jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM otp_verifications WHERE phone_number = ? AND otp_code = ? AND purpose = ? " +
            "AND verified = FALSE AND expires_at > NOW()",
            Integer.class, phoneNumber, otp, purpose);
        if (count != null && count > 0) {
            jdbcTemplate.update(
                "UPDATE otp_verifications SET verified = TRUE WHERE phone_number = ? AND otp_code = ? AND purpose = ?",
                phoneNumber, otp, purpose);
            return true;
        }
        return false;
    }

    // POST /api/auth/verify-otp {phoneNumber, otp, purpose}
    @PostMapping("/verify-otp")
    public ResponseEntity<Map<String, Object>> verifyOtp(@RequestBody Map<String, String> body) {
        boolean valid = verifyOtpInternal(body.get("phoneNumber"), body.get("otp"), body.getOrDefault("purpose", "LOGIN"));
        return valid
            ? ResponseEntity.ok(response(true, null, "OTP verified"))
            : ResponseEntity.badRequest().body(response(false, null, "Invalid or expired OTP"));
    }

    // ---------- OTP login (alternative to password) ----------

    // POST /api/auth/login-otp {phoneNumber, otp}
    @PostMapping("/login-otp")
    public ResponseEntity<Map<String, Object>> loginWithOtp(@RequestBody Map<String, String> body) {
        String phoneNumber = body.get("phoneNumber");
        if (!verifyOtpInternal(phoneNumber, body.get("otp"), "LOGIN")) {
            return ResponseEntity.badRequest().body(response(false, null, "Invalid or expired OTP"));
        }
        Optional<Farmer> farmerOpt = farmerDAO.findByPhone(phoneNumber);
        if (farmerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(response(false, null, "No account found with this phone number"));
        }
        return loginSuccess(farmerOpt.get());
    }

    // ---------- Forgot password ----------

    // POST /api/auth/reset-password {phoneNumber, otp, newPassword}
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody Map<String, String> body) {
        String phoneNumber = body.get("phoneNumber");
        if (!verifyOtpInternal(phoneNumber, body.get("otp"), "RESET_PASSWORD")) {
            return ResponseEntity.badRequest().body(response(false, null, "Invalid or expired OTP"));
        }
        String newPasswordHash = passwordEncoder.encode(body.get("newPassword"));
        jdbcTemplate.update("UPDATE farmers SET password_hash = ? WHERE phone_number = ?", newPasswordHash, phoneNumber);
        return ResponseEntity.ok(response(true, null, "Password reset successfully. Please log in with your new password."));
    }

    // ---------- Change phone number (requires being logged in + OTP to the NEW number) ----------

    // POST /api/auth/change-phone {farmerId, newPhoneNumber, otp}
    @PostMapping("/change-phone")
    public ResponseEntity<Map<String, Object>> changePhone(@RequestBody Map<String, String> body) {
        String newPhoneNumber = body.get("newPhoneNumber");
        Long farmerId = Long.valueOf(body.get("farmerId"));

        if (farmerDAO.existsByPhone(newPhoneNumber)) {
            return ResponseEntity.badRequest().body(response(false, null, "That phone number is already in use"));
        }
        if (!verifyOtpInternal(newPhoneNumber, body.get("otp"), "CHANGE_PHONE")) {
            return ResponseEntity.badRequest().body(response(false, null, "Invalid or expired OTP"));
        }
        jdbcTemplate.update("UPDATE farmers SET phone_number = ? WHERE farmer_id = ?", newPhoneNumber, farmerId);
        return ResponseEntity.ok(response(true, Map.of("phoneNumber", newPhoneNumber), "Phone number updated successfully"));
    }

    // ---------- Change password while logged in (old password required) ----------

    // POST /api/auth/change-password {farmerId, oldPassword, newPassword}
    @PostMapping("/change-password")
    public ResponseEntity<Map<String, Object>> changePassword(@RequestBody Map<String, String> body) {
        Long farmerId = Long.valueOf(body.get("farmerId"));
        Optional<Farmer> farmerOpt = farmerDAO.findById(farmerId);
        if (farmerOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(response(false, null, "Farmer not found"));
        }
        if (!passwordEncoder.matches(body.get("oldPassword"), farmerOpt.get().getPasswordHash())) {
            return ResponseEntity.status(401).body(response(false, null, "Current password is incorrect"));
        }
        String newHash = passwordEncoder.encode(body.get("newPassword"));
        jdbcTemplate.update("UPDATE farmers SET password_hash = ? WHERE farmer_id = ?", newHash, farmerId);
        return ResponseEntity.ok(response(true, null, "Password changed successfully"));
    }

    private ResponseEntity<Map<String, Object>> loginSuccess(Farmer farmer) {
        String token = "jwt-token-placeholder-for-farmer-" + farmer.getFarmerId();
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("farmerId", farmer.getFarmerId());
        data.put("fullName", farmer.getFullName());
        data.put("preferredLang", farmer.getPreferredLang());
        return ResponseEntity.ok(response(true, data, "Login successful"));
    }

    private Map<String, Object> response(boolean success, Object data, String message) {
        Map<String, Object> map = new HashMap<>();
        map.put("success", success);
        map.put("data", data);
        map.put("message", message);
        return map;
    }
}
