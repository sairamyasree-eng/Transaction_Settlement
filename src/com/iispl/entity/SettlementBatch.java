package com.iispl.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import com.iispl.utility.SettlementUtility;
import com.iispl.utility.ValidationUtility;

public final class SettlementBatch {

    private final String batchId;
    private final LocalDate date;
    private final List<Transaction> transactions;
    private final BigDecimal totalAmount;
    private final int recordCount;

    public SettlementBatch(String batchId,
                           LocalDate date,
                           List<Transaction> transactions) {

        this.batchId = SettlementUtility.generateBatchId();
        this.date = ValidationUtility.requireNonNull(date, "Settlement Date");
        this.transactions = List.copyOf(
                ValidationUtility.requireNonNull(transactions, "Transaction List")
        );

        this.recordCount = this.transactions.size();

        this.totalAmount = this.transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public String getBatchId() { return batchId; }
    public LocalDate getDate() { return date; }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    public BigDecimal getTotalAmount() { return totalAmount; }

    public int getRecordCount() { return recordCount; }

    @Override
    public String toString() {
        return "SettlementBatch{" +
                "batchId='" + batchId + '\'' +
                ", date=" + date +
                ", totalAmount=" + totalAmount +
                ", recordCount=" + recordCount +
                '}';
    }
}