package com.iispl.utility;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Scanner;

import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;
import com.iispl.service.SettlementService;
import com.iispl.service.SettlementServiceImpl;
import com.iispl.service.TransactionService;
import com.iispl.service.TransactionServiceImpl;

public class TransactionSettlementUtility {

    public static void main(String[] args) {

        TransactionService transactionService = new TransactionServiceImpl();
        SettlementService settlementService = new SettlementServiceImpl();
        Scanner scanner = new Scanner(System.in);

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("     IISPL TRANSACTION SETTLEMENT MENU  ");
            System.out.println("========================================");
            System.out.println(" 1. View All Transactions");
            System.out.println(" 2. View Successful Transactions");
            System.out.println(" 3. View Failed Transactions");
            System.out.println(" 4. View Debit Transactions");
            System.out.println(" 5. View Credit Transactions");
            System.out.println(" 6. View Grand Total Amount");
            System.out.println(" 7. Create Settlement Batch (Successful Txns)");
            System.out.println(" 8. Fetch Batch by ID");
            System.out.println(" 9. View All Batches");
            System.out.println("10. Create Transaction Manually");
            System.out.println(" 0. Exit");
            System.out.println("========================================");
            System.out.print(" Enter your choice: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // consume newline

            switch (choice) {

                case 1:
                    System.out.println("\n===== ALL TRANSACTIONS =====");
                    List<Transaction> all = transactionService.getAllTransactions();
                    if (all.isEmpty()) {
                        System.out.println("No transactions found.");
                    } else {
                        all.forEach(System.out::println);
                        System.out.println("Total records: " + all.size());
                    }
                    break;

                case 2:
                    System.out.println("\n===== SUCCESSFUL TRANSACTIONS =====");
                    List<Transaction> successful = SettlementUtility.filterSuccessful(
                            transactionService.getAllTransactions()
                    );
                    if (successful.isEmpty()) {
                        System.out.println("No successful transactions found.");
                    } else {
                        successful.forEach(System.out::println);
                        System.out.println("Total records: " + successful.size());
                    }
                    break;

                case 3:
                    System.out.println("\n===== FAILED TRANSACTIONS =====");
                    List<Transaction> failed = SettlementUtility.filterFailed(
                            transactionService.getAllTransactions()
                    );
                    if (failed.isEmpty()) {
                        System.out.println("No failed transactions found.");
                    } else {
                        failed.forEach(System.out::println);
                        System.out.println("Total records: " + failed.size());
                    }
                    break;

                case 4:
                    System.out.println("\n===== DEBIT TRANSACTIONS =====");
                    List<Transaction> debits = SettlementUtility.filterDebits(
                            transactionService.getAllTransactions()
                    );
                    if (debits.isEmpty()) {
                        System.out.println("No debit transactions found.");
                    } else {
                        debits.forEach(System.out::println);
                        System.out.println("Total records: " + debits.size());
                    }
                    break;

                case 5:
                    System.out.println("\n===== CREDIT TRANSACTIONS =====");
                    List<Transaction> credits = SettlementUtility.filterCredits(
                            transactionService.getAllTransactions()
                    );
                    if (credits.isEmpty()) {
                        System.out.println("No credit transactions found.");
                    } else {
                        credits.forEach(System.out::println);
                        System.out.println("Total records: " + credits.size());
                    }
                    break;

                case 6:
                    System.out.println("\n===== GRAND TOTAL AMOUNT =====");
                    List<Transaction> allForTotal = transactionService.getAllTransactions();
                    System.out.println("Grand Total : " + SettlementUtility.calculateTotalAmount(allForTotal));
                    break;

                case 7:
                    System.out.println("\n===== CREATE SETTLEMENT BATCH =====");
                    List<Transaction> successfulTxns = SettlementUtility.filterSuccessful(
                            transactionService.getAllTransactions()
                    );
                    if (successfulTxns.isEmpty()) {
                        System.out.println("No successful transactions available to settle.");
                        break;
                    }
                    SettlementBatch savedBatch = settlementService.createBatch(
                            SettlementUtility.generateBatchId(),
                            LocalDate.now(),
                            successfulTxns
                    );
                    System.out.println("Batch created successfully!");
                    System.out.println("Batch ID     : " + savedBatch.getBatchId());
                    System.out.println("Date         : " + savedBatch.getDate());
                    System.out.println("Record Count : " + savedBatch.getRecordCount());
                    System.out.println("Total Amount : " + savedBatch.getTotalAmount());
                    break;

                case 8:
                    System.out.println("\n===== FETCH BATCH BY ID =====");
                    System.out.print("Enter Batch ID: ");
                    String batchId = scanner.nextLine().trim();
                    try {
                        SettlementBatch batch = settlementService.getBatchById(batchId);
                        System.out.println(batch);
                        System.out.println("Transactions in batch:");
                        batch.getTransactions().forEach(System.out::println);
                    } catch (Exception e) {
                        System.out.println("Batch not found: " + e.getMessage());
                    }
                    break;

                case 9:
                    System.out.println("\n===== ALL SETTLEMENT BATCHES =====");
                    List<SettlementBatch> allBatches = settlementService.getAllBatches();
                    if (allBatches.isEmpty()) {
                        System.out.println("No batches found.");
                    } else {
                        allBatches.forEach(System.out::println);
                        System.out.println("Total batches: " + allBatches.size());
                    }
                    break;
                case 10:
                    System.out.println("\n===== CREATE TRANSACTION MANUALLY =====");

                    // TXN ID (auto-generated)
                    String txnId = TransactionUtility.generateTxnId();
                    System.out.println("Auto-generated Txn ID: " + txnId);

                    // CHANNEL
                    System.out.println("\nSelect Channel:");
                    System.out.println(" 1. ATM");
                    System.out.println(" 2. UPI");
                    System.out.println(" 3. POS");
                    System.out.println(" 4. NETBANKING");
                    System.out.print("Enter choice: ");
                    int channelChoice = scanner.nextInt();
                    scanner.nextLine();

                    Transaction.Channel channel = null;
                    switch (channelChoice) {
                        case 1 -> channel = Transaction.Channel.ATM;
                        case 2 -> channel = Transaction.Channel.UPI;
                        case 3 -> channel = Transaction.Channel.POS;
                        case 4 -> channel = Transaction.Channel.NETBANKING;
                        default -> {
                            System.out.println("Invalid channel. Returning to menu.");
                            break;
                        }
                    }

                    // AMOUNT
                    System.out.print("\nEnter Amount (e.g. 1500.00): ");
                    BigDecimal amount;
                    try {
                        amount = new BigDecimal(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid amount. Returning to menu.");
                        break;
                    }

                    // TRANSACTION TIME (auto-generated)
                    LocalDateTime txnTime = TransactionUtility.generateTxnTime();
                    System.out.println("Auto-generated Txn Time: " + txnTime);

                    // DR/CR
                    System.out.println("\nSelect Debit/Credit:");
                    System.out.println(" 1. DEBIT");
                    System.out.println(" 2. CREDIT");
                    System.out.print("Enter choice: ");
                    int drCrChoice = scanner.nextInt();
                    scanner.nextLine();

                    Transaction.DrCr drCr = null;
                    switch (drCrChoice) {
                        case 1 -> drCr = Transaction.DrCr.DEBIT;
                        case 2 -> drCr = Transaction.DrCr.CREDIT;
                        default -> {
                            System.out.println("Invalid choice. Returning to menu.");
                            break;
                        }
                    }

                    // STATUS
                    System.out.println("\nSelect Status:");
                    System.out.println(" 1. SUCCESS");
                    System.out.println(" 2. FAILED");
                    System.out.print("Enter choice: ");
                    int statusChoice = scanner.nextInt();
                    scanner.nextLine();

                    Transaction.Status status = null;
                    switch (statusChoice) {
                        case 1 -> status = Transaction.Status.SUCCESS;
                        case 2 -> status = Transaction.Status.FAILED;
                        default -> {
                            System.out.println("Invalid choice. Returning to menu.");
                            break;
                        }
                    }

                    // CREATE & SAVE
                    try {
                        Transaction newTxn = new Transaction(txnId, channel, amount, txnTime, drCr, status);
                        transactionService.createTransaction(newTxn);
                        System.out.println("\nTransaction created successfully!");
                        System.out.println(newTxn);
                    } catch (Exception e) {
                        System.out.println("Failed to create transaction: " + e.getMessage());
                    }

                    break;
                case 0:
                    System.out.println("\nExiting... Goodbye!");
                    running = false;
                    break;

                default:
                    System.out.println("\nInvalid choice. Please enter a number between 0 and 9.");
            }
        }

        scanner.close();
    }
}