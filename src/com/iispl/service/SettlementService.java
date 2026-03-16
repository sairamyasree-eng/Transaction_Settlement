package com.iispl.service;

import java.time.LocalDate;
import java.util.List;

import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;

public interface SettlementService {

    SettlementBatch createBatch(String batchId, LocalDate date, List<Transaction> transactions);

    SettlementBatch getBatchById(String batchId);

    List<SettlementBatch> getAllBatches();
}