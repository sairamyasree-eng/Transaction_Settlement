package com.iispl.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.entity.SettlementBatch;
import com.iispl.entity.Transaction;

public class SettlementBatchDaoImpl implements SettlementBatchDao {

    @Override
    public void saveBatch(SettlementBatch batch) {
        String batchSql = """
                INSERT INTO settlement_batch (batch_id, batch_date)
                VALUES (?, ?)
                """;

        String txnSql = """
                INSERT INTO transactions
                    (txn_id, channel, amount, txn_time, dr_cr, status, batch_id)
                VALUES
                    (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = ConnectionPool.getDataSource().getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement batchPs = conn.prepareStatement(batchSql);
                 PreparedStatement txnPs   = conn.prepareStatement(txnSql)) {

                // Save batch
                batchPs.setString(1, batch.getBatchId());
                batchPs.setDate(2, Date.valueOf(batch.getDate()));
                batchPs.executeUpdate();

                // Save each transaction
                for (Transaction txn : batch.getTransactions()) {
                    txnPs.setString(1, txn.getTxnId());
                    txnPs.setString(2, txn.getChannel().name());        //  Enum → String
                    txnPs.setBigDecimal(3, txn.getAmount());
                    txnPs.setTimestamp(4, Timestamp.valueOf(txn.getTxnTime()));
                    txnPs.setString(5, txn.getDrCr().name());           //  Enum → String
                    txnPs.setString(6, txn.getStatus().name());         //  Enum → String
                    txnPs.setString(7, batch.getBatchId());
                    txnPs.addBatch();
                }
                txnPs.executeBatch();

                conn.commit();
                System.out.println("Batch saved   : " + batch.getBatchId());
                System.out.println("Total amount  : " + batch.getTotalAmount());
                System.out.println("Record count  : " + batch.getRecordCount());

            } catch (SQLException e) {
                conn.rollback();
                throw new RuntimeException("Batch save failed, rolled back: " + e.getMessage(), e);
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB connection failed: " + e.getMessage(), e);
        }
    }

    @Override
    public SettlementBatch getBatchById(String batchId) {
        String batchSql = "SELECT * FROM settlement_batch WHERE batch_id = ?";
        String txnSql   = "SELECT * FROM transactions WHERE batch_id = ?";

        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement batchPs = conn.prepareStatement(batchSql);
             PreparedStatement txnPs   = conn.prepareStatement(txnSql)) {

            batchPs.setString(1, batchId);
            ResultSet batchRs = batchPs.executeQuery();

            if (!batchRs.next()) {
                throw new RuntimeException("Batch not found: " + batchId);
            }

            txnPs.setString(1, batchId);
            ResultSet txnRs = txnPs.executeQuery();

            List<Transaction> transactions = new ArrayList<>();
            while (txnRs.next()) {
                transactions.add(new Transaction(
                    txnRs.getString("txn_id"),
                    Transaction.Channel.valueOf(txnRs.getString("channel")), //  String → Enum
                    txnRs.getBigDecimal("amount"),
                    txnRs.getTimestamp("txn_time").toLocalDateTime(),
                    Transaction.DrCr.valueOf(txnRs.getString("dr_cr")),      //  String → Enum
                    Transaction.Status.valueOf(txnRs.getString("status"))    //  String → Enum
                ));
            }

            return new SettlementBatch(
                batchRs.getString("batch_id"),
                batchRs.getDate("batch_date").toLocalDate(),
                transactions
            );

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch batch: " + e.getMessage(), e);
        }
    }

    @Override
    public List<SettlementBatch> getAllBatches() {
        String sql = "SELECT * FROM settlement_batch ORDER BY batch_date";
        List<SettlementBatch> batches = new ArrayList<>();

        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                batches.add(getBatchById(rs.getString("batch_id")));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch all batches: " + e.getMessage(), e);
        }
        return batches;
    }
}