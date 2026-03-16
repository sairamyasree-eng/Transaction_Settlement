package com.iispl.dao;

import java.util.List;

import com.iispl.entity.Transaction;

public interface TransactionDao {
    void saveTransaction(Transaction transaction);
    void saveAll(List<Transaction> transactions, String batchId);
    List<Transaction> getAllTransactions();
    List<Transaction> getTransactionsByBatchId(String batchId);
}