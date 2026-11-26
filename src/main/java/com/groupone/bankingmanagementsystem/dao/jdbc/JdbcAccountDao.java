package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.util.AccountFactory;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** JDBC implementation of {@link AccountDao}. */
public final class JdbcAccountDao implements AccountDao {

    /** Columns shared by normal reads and row locking. */
    private static final String COLUMNS =
            "account_id, account_number, customer_id, account_type, balance, status, created_at";

    /** {@inheritDoc} */
    @Override
    public long insert(Connection connection, Account account) throws SQLException {
        String sql = "INSERT INTO accounts "
                + "(account_number, customer_id, account_type, balance, status) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, account.getAccountNumber());
            statement.setLong(2, account.getCustomerId());
            statement.setString(3, account.getType().name());
            statement.setBigDecimal(4, account.getBalance());
            statement.setString(5, account.getStatus().name());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Account insert did not return an id.");
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM accounts WHERE account_number = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<Account> findForUpdate(Connection connection, String accountNumber) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM accounts WHERE account_number = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(map(result)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Account> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM accounts ORDER BY account_id DESC";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            return readAll(result);
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Account> findByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM accounts WHERE customer_id = ? ORDER BY account_id";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                return readAll(result);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateBalance(Connection connection, long accountId, BigDecimal balance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, balance);
            statement.setLong(2, accountId);
            return statement.executeUpdate() == 1;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean debitIfSufficient(Connection connection, long accountId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_id = ? AND status = 'ACTIVE' AND balance >= ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, amount);
            statement.setLong(2, accountId);
            statement.setBigDecimal(3, amount);
            return statement.executeUpdate() == 1;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean credit(Connection connection, long accountId, BigDecimal amount) throws SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? "
                + "WHERE account_id = ? AND status = 'ACTIVE'";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, amount);
            statement.setLong(2, accountId);
            return statement.executeUpdate() == 1;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateStatus(Connection connection, long accountId, AccountStatus status) throws SQLException {
        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, status.name());
            statement.setLong(2, accountId);
            return statement.executeUpdate() == 1;
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean exists(String accountNumber) throws SQLException {
        String sql = "SELECT 1 FROM accounts WHERE account_number = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    /**
     * Reads all rows from a result set.
     *
     * @param result current result set
     * @return mapped accounts
     */
    private List<Account> readAll(ResultSet result) throws SQLException {
        List<Account> accounts = new ArrayList<>();
        while (result.next()) {
            accounts.add(map(result));
        }
        return accounts;
    }

    /**
     * Builds the correct account subclass using {@link AccountFactory}.
     *
     * @param result current result set
     * @return mapped account
     */
    private Account map(ResultSet result) throws SQLException {
        Timestamp created = result.getTimestamp("created_at");
        return AccountFactory.create(
                com.groupone.bankingmanagementsystem.model.AccountType.fromDatabase(
                        result.getString("account_type")),
                result.getLong("account_id"),
                result.getString("account_number"),
                result.getLong("customer_id"),
                result.getBigDecimal("balance"),
                AccountStatus.fromDatabase(result.getString("status")),
                created == null ? null : created.toLocalDateTime());
    }
}
