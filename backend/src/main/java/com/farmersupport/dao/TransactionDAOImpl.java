package com.farmersupport.dao;

import com.farmersupport.model.Transaction;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

@Repository
public class TransactionDAOImpl implements TransactionDAO {

    private final JdbcTemplate jdbcTemplate;

    public TransactionDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Long save(Transaction t) {
        String receiptNumber = "RCPT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String sql = "INSERT INTO transactions (farmer_id, order_id, amount, payment_mode, upi_ref_id, status, receipt_number) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setLong(1, t.getFarmerId());
            if (t.getOrderId() != null) ps.setLong(2, t.getOrderId()); else ps.setNull(2, java.sql.Types.BIGINT);
            ps.setBigDecimal(3, t.getAmount());
            ps.setString(4, t.getPaymentMode());
            ps.setString(5, t.getUpiRefId());
            ps.setString(6, t.getStatus() != null ? t.getStatus() : "PENDING");
            ps.setString(7, receiptNumber);
            return ps;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Override
    public List<Transaction> findByFarmerId(Long farmerId) {
        return jdbcTemplate.query(
            "SELECT * FROM transactions WHERE farmer_id = ? ORDER BY created_at DESC",
            (rs, rowNum) -> {
                Transaction t = new Transaction();
                t.setTransactionId(rs.getLong("transaction_id"));
                t.setFarmerId(rs.getLong("farmer_id"));
                t.setAmount(rs.getBigDecimal("amount"));
                t.setPaymentMode(rs.getString("payment_mode"));
                t.setUpiRefId(rs.getString("upi_ref_id"));
                t.setStatus(rs.getString("status"));
                t.setReceiptNumber(rs.getString("receipt_number"));
                return t;
            }, farmerId);
    }

    @Override
    public void updateStatus(Long transactionId, String status) {
        jdbcTemplate.update("UPDATE transactions SET status = ? WHERE transaction_id = ?", status, transactionId);
    }
}
