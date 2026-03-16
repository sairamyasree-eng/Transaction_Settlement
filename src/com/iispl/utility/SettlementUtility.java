package com.iispl.utility;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;

public final class SettlementUtility {

    private SettlementUtility() {
        // Utility class — no instantiation allowed
    }

    //  Auto-generates a fresh UUID for every new batch
    public static String generateBatchId() {
        return UUID.randomUUID().toString();
    }

    //  Auto-generates today's date as settlement date
    public static LocalDate generateBatchDate() {
        return LocalDate.now();
    }

    //  Calculates total amount of all transactions in a batch
    // SettlementBatch already does this but this is useful
    // before the batch object is created
    public static BigDecimal calculateTotalAmount(List<Transaction> transactions) {
        ValidationUtility.requireNonNull(transactions, "Transaction List");
        return transactions.stream()
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    //  Filters only SUCCESSFUL transactions from a list
    public static List<Transaction> filterSuccessful(List<Transaction> transactions) {
        ValidationUtility.requireNonNull(transactions, "Transaction List");
        return transactions.stream()
                .filter(t -> t.getStatus() == Transaction.Status.SUCCESS)
                .collect(Collectors.toList());
    }

    //  Filters only FAILED transactions from a list
    public static List<Transaction> filterFailed(List<Transaction> transactions) {
        ValidationUtility.requireNonNull(transactions, "Transaction List");
        return transactions.stream()
                .filter(t -> t.getStatus() == Transaction.Status.FAILED)
                .collect(Collectors.toList());
    }

    // Filters only DEBIT transactions from a list
    public static List<Transaction> filterDebits(List<Transaction> transactions) {
        ValidationUtility.requireNonNull(transactions, "Transaction List");
        return transactions.stream()
                .filter(t -> t.getDrCr() == Transaction.DrCr.DEBIT)
                .collect(Collectors.toList());
    }

    //  Filters only CREDIT transactions from a list
    public static List<Transaction> filterCredits(List<Transaction> transactions) {
        ValidationUtility.requireNonNull(transactions, "Transaction List");
        return transactions.stream()
                .filter(t -> t.getDrCr() == Transaction.DrCr.CREDIT)
                .collect(Collectors.toList());
    }

    //  Checks if a batch date is today
    public static boolean isTodaysBatch(SettlementBatch batch) {
        ValidationUtility.requireNonNull(batch, "Settlement Batch");
        return batch.getDate().isEqual(LocalDate.now());
    }

    //  Checks if batch has minimum required transactions
    public static boolean hasSufficientTransactions(SettlementBatch batch, int minRequired) {
        ValidationUtility.requireNonNull(batch, "Settlement Batch");
        return batch.getRecordCount() >= minRequired;
    }
    
 //  Replaces generateBatchId() — cleaner name
    public static String uniqueBatchId() {
        return UUID.randomUUID().toString().substring(0,3);
    }
}