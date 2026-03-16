package com.iispl.service;

import java.time.LocalDate;
import java.util.List;
import com.iispl.builder.SettlementBatchBuilder;
import com.iispl.dao.SettlementBatchDao;
import com.iispl.dao.SettlementBatchDaoImpl;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;

public class SettlementServiceImpl implements SettlementService {

    private final SettlementBatchDao batchDao = new SettlementBatchDaoImpl();

    @Override
    public SettlementBatch createBatch(String batchId, LocalDate date,
                                       List<Transaction> transactions) {
        SettlementBatchBuilder builder = new SettlementBatchBuilder()
                .batchId(batchId)
                .date(date);

        for (Transaction txn : transactions) {
            builder.addTransaction(txn);
        }

        SettlementBatch batch = builder.build();
        batchDao.saveBatch(batch);  // ← Saves to PostgreSQL
        return batch;
    }

    @Override
    public SettlementBatch getBatchById(String batchId) {
        return batchDao.getBatchById(batchId); // ← Fetches from PostgreSQL
    }

    @Override
    public List<SettlementBatch> getAllBatches() {
        return batchDao.getAllBatches(); // ← Fetches all from PostgreSQL
    }
}