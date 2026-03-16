package com.iispl.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.iispl.connectionpool.ConnectionPool;
import com.iispl.entity.Channel;
import com.iispl.entity.DrCr;
import com.iispl.entity.Transaction;
import com.iispl.entity.TxnStatus;

public class TransactionDaoImpl implements TransactionDao {

    private static final String INSERT_TXN = """
            INSERT INTO transactions
                (txn_id, channel, amount, txn_time, dr_cr, status, from_bank, to_bank, batch_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT (txn_id) DO NOTHING
            """;

    private static final String SELECT_ALL = """
            SELECT txn_id, channel, amount, txn_time, dr_cr, status, from_bank, to_bank
            FROM   transactions
            ORDER  BY txn_time
            """;

    private static final String SELECT_BY_BATCH = """
            SELECT txn_id, channel, amount, txn_time, dr_cr, status, from_bank, to_bank
            FROM   transactions
            WHERE  batch_id = ?
            ORDER  BY txn_time
            """;

    @Override
    public void saveTransaction(Transaction txn) {
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_TXN)) {

            setTxnParams(ps, txn, null);
            ps.executeUpdate();
            System.out.println("[DAO] Transaction saved: " + txn.getTxnId());

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save transaction: " + e.getMessage(), e);
        }
    }

    @Override
    public void saveAll(List<Transaction> transactions, String batchId) {
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_TXN)) {

            conn.setAutoCommit(false);
            for (Transaction txn : transactions) {
                setTxnParams(ps, txn, batchId);
                ps.addBatch();
            }
            ps.executeBatch();
            conn.commit();

        } catch (SQLException e) {
            throw new RuntimeException("Batch insert failed: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch transactions: " + e.getMessage(), e);
        }
        return list;
    }

    @Override
    public List<Transaction> getTransactionsByBatchId(String batchId) {
        List<Transaction> list = new ArrayList<>();
        try (Connection conn = ConnectionPool.getDataSource().getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_BATCH)) {
            ps.setString(1, batchId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to fetch txns for batch: " + e.getMessage(), e);
        }
        return list;
    }

    // ── Helpers ───────────────────────────────────────────────────────────
    private void setTxnParams(PreparedStatement ps, Transaction t, String batchId)
            throws SQLException {
        ps.setString(1, t.getTxnId());
        ps.setString(2, t.getChannel().name());
        ps.setBigDecimal(3, t.getAmount());
        ps.setTimestamp(4, Timestamp.valueOf(t.getTxnTime()));
        ps.setString(5, t.getDrCr().name());
        ps.setString(6, t.getStatus().name());
        ps.setString(7, t.getFromBank());
        ps.setString(8, t.getToBank());
        if (batchId != null) ps.setString(9, batchId);
        else ps.setNull(9, java.sql.Types.VARCHAR);
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getString("txn_id"),
                Channel.valueOf(rs.getString("channel")),
                rs.getBigDecimal("amount"),
                rs.getTimestamp("txn_time").toLocalDateTime(),
                DrCr.valueOf(rs.getString("dr_cr")),
                TxnStatus.valueOf(rs.getString("status")),
                rs.getString("from_bank"),
                rs.getString("to_bank")
        );
    }
}