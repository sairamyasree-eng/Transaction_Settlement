package com.iispl.builder;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.iispl.entity.BatchStatus;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;
import com.iispl.utility.ValidationUtility;

/**
 * Builder for SettlementBatch.
 * Validates uniqueness of txnId eagerly (fail-fast).
 */
public class SettlementBatchBuilder {

    private String    batchId;
    private LocalDate date;
    private BatchStatus status = BatchStatus.INITIATED;

    private final List<Transaction> transactions = new ArrayList<>();
    private final Set<String>       txnIds       = new HashSet<>();

    public SettlementBatchBuilder batchId(String batchId) {
        this.batchId = ValidationUtility.requireNonBlank(batchId, "Batch ID");
        return this;
    }

    public SettlementBatchBuilder date(LocalDate date) {
        this.date = ValidationUtility.requireNonNull(date, "Settlement Date");
        return this;
    }

    public SettlementBatchBuilder status(BatchStatus status) {
        this.status = ValidationUtility.requireNonNull(status, "Batch Status");
        return this;
    }

    public SettlementBatchBuilder addTransaction(Transaction txn) {
        ValidationUtility.requireNonNull(txn, "Transaction");
        if (!txnIds.add(txn.getTxnId())) {
            throw new IllegalArgumentException(
                    "Duplicate transaction ID: " + txn.getTxnId());
        }
        transactions.add(txn);
        return this;
    }

    public SettlementBatchBuilder addAll(Collection<Transaction> txns) {
        ValidationUtility.requireNonNull(txns, "Transaction List");
        txns.forEach(this::addTransaction);
        return this;
    }

    public SettlementBatch build() {
        if (transactions.isEmpty()) {
            throw new IllegalStateException("Batch must contain at least one transaction");
        }
        ValidationUtility.requireNonBlank(batchId, "Batch ID");
        ValidationUtility.requireNonNull(date, "Settlement Date");
        return new SettlementBatch(batchId, date, transactions, status);
    }
}