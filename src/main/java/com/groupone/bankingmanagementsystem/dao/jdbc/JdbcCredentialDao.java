package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.CredentialDao;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** JDBC implementation for hashed customer PINs. */
public final class JdbcCredentialDao implements CredentialDao {

    /** {@inheritDoc} */
    @Override
    public void insertCustomerHash(Connection connection, long customerId, String passwordHash) throws SQLException {
        String sql = "INSERT INTO customer_credentials (customer_id, password_hash) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            statement.setString(2, passwordHash);
            statement.executeUpdate();
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> findHashByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT cc.password_hash FROM customer_credentials cc "
                + "JOIN accounts a ON a.customer_id = cc.customer_id "
                + "WHERE a.account_number = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(result.getString(1)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public Optional<String> findHashByCustomerId(long customerId) throws SQLException {
        String sql = "SELECT password_hash FROM customer_credentials WHERE customer_id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(result.getString(1)) : Optional.empty();
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean updateCustomerHash(Connection connection, long customerId, String passwordHash) throws SQLException {
        String sql = "UPDATE customer_credentials SET password_hash = ? WHERE customer_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, passwordHash);
            statement.setLong(2, customerId);
            return statement.executeUpdate() == 1;
        }
    }
}
