package com.farmersupport.dao;

import com.farmersupport.model.Transaction;
import java.util.List;

public interface TransactionDAO {
    Long save(Transaction transaction);
    List<Transaction> findByFarmerId(Long farmerId);
    void updateStatus(Long transactionId, String status);
}
