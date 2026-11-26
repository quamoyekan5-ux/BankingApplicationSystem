package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.TransactionDao;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.model.TransactionStatus;
import com.groupone.bankingmanagementsystem.model.TransactionType;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/** JDBC implementation for the transaction ledger. */
public final class JdbcTransactionDao implements TransactionDao {

    /** Columns used by both history queries. */
    private static final String COLUMNS =
            "transaction_id, reference, account_id, type, amount, balance_after, status, "
            + "related_account_number, description, created_at";

    /** {@inheritDoc} */
    @Override
    public void insert(Connection connection, Transaction transaction) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(reference, account_id, type, amount, balance_after, status, "
                + "related_account_number, description) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transaction.getReference());
            statement.setLong(2, transaction.getAccountId());
            statement.setString(3, transaction.getType().name());
            statement.setBigDecimal(4, transaction.getAmount());
            statement.setBigDecimal(5, transaction.getBalanceAfter());
            statement.setString(6, transaction.getStatus().name());
            statement.setString(7, transaction.getRelatedAccountNumber());
            statement.setString(8, transaction.getDescription());
            statement.executeUpdate();
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Transaction> findByAccountId(long accountId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM transactions WHERE account_id = ? "
                + "ORDER BY created_at DESC, transaction_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Transaction> findAll(int limit) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM transactions "
                + "ORDER BY created_at DESC, transaction_id DESC LIMIT ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, limit);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    /**
     * Maps all result rows.
     *
     * @param result current result set
     * @return transaction list
     */
    private List<Transaction> readAll(ResultSet result) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        while (result.next()) {
            Timestamp created = result.getTimestamp("created_at");
            transactions.add(new Transaction(
                    result.getLong("transaction_id"),
                    result.getString("reference"),
                    result.getLong("account_id"),
                    TransactionType.fromDatabase(result.getString("type")),
                    result.getBigDecimal("amount"),
                    result.getBigDecimal("balance_after"),
                    TransactionStatus.fromDatabase(result.getString("status")),
                    result.getString("related_account_number"),
                    result.getString("description"),
                    created == null ? null : created.toLocalDateTime()));
        }
        return transactions;
    }
}
