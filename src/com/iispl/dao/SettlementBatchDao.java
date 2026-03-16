package com.iispl.dao;

import java.time.LocalDate;
import java.util.List;

import com.iispl.entity.BatchStatus;
import com.iispl.entity.SettlementBatch;

public interface SettlementBatchDao {

    void saveBatch(SettlementBatch batch);
    SettlementBatch getBatchById(String batchId);
    List<SettlementBatch> getAllBatches();
    void updateStatus(String batchId, BatchStatus status);

    /** Next sequence number for a given date (for BatchYYYYMMDDnnn ID) */
    int nextSequenceForDate(LocalDate date);

    /** Lightweight header used for listing (avoids loading all transactions) */
    record BatchHeader(String batchId, LocalDate date, BatchStatus status, int recordCount) {}

    List<BatchHeader> getAllBatchHeaders();
}