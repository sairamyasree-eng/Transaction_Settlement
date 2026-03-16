package com.iispl.utility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.iispl.entity.Transaction;

public final class TransactionUtility {

    private TransactionUtility() {
        // Utility class — no instantiation allowed
    }

    //  Auto-generates a fresh UUID for every new transaction
    public static String generateTxnId() {
        return UUID.randomUUID().toString();
    }

    //  Auto-generates current timestamp for transaction time
    public static LocalDateTime generateTxnTime() {
        return LocalDateTime.now();
    }

    //  Checks if a transaction ID already exists in the list
    // Used to prevent duplicate transactions before hitting DB
    public static boolean isDuplicateTxnId(String txnId, List<Transaction> existing) {
        ValidationUtility.requireValidUUID(txnId, "Transaction ID");
        return existing.stream()
                .anyMatch(t -> t.getTxnId().equals(txnId));
    }

    //  Validates channel string matches allowed enum values
    // Used when receiving channel as raw String (e.g. from input/file)
    public static Transaction.Channel parseChannel(String channel) {
        ValidationUtility.requireNonBlank(channel, "Channel");
        try {
            return Transaction.Channel.valueOf(channel.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid channel: " + channel +
                " | Allowed: ATM, UPI, POS, NETBANKING"
            );
        }
    }

    //  Validates DrCr string matches allowed enum values
    public static Transaction.DrCr parseDrCr(String drCr) {
        ValidationUtility.requireNonBlank(drCr, "Debit/Credit Type");
        try {
            return Transaction.DrCr.valueOf(drCr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid DrCr: " + drCr +
                " | Allowed: DEBIT, CREDIT"
            );
        }
    }

    //  Validates Status string matches allowed enum values
    public static Transaction.Status parseStatus(String status) {
        ValidationUtility.requireNonBlank(status, "Status");
        try {
            return Transaction.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                "Invalid status: " + status +
                " | Allowed: SUCCESS, FAILED"
            );
        }
    }

    //  Checks if a transaction is a DEBIT
    public static boolean isDebit(Transaction txn) {
        ValidationUtility.requireNonNull(txn, "Transaction");
        return txn.getDrCr() == Transaction.DrCr.DEBIT;
    }

    //  Checks if a transaction is a CREDIT
    public static boolean isCredit(Transaction txn) {
        ValidationUtility.requireNonNull(txn, "Transaction");
        return txn.getDrCr() == Transaction.DrCr.CREDIT;
    }

    //  Checks if transaction was successful
    public static boolean isSuccessful(Transaction txn) {
        ValidationUtility.requireNonNull(txn, "Transaction");
        return txn.getStatus() == Transaction.Status.SUCCESS;
    }
    
 //  Replaces generateTxnId() — cleaner name
    public static String uniqueTxnId() {
        return UUID.randomUUID().toString().substring(0,3);
    }
}