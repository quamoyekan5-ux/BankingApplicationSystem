package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.AdminAuth;
import com.groupone.bankingmanagementsystem.dao.AdminDao;
import com.groupone.bankingmanagementsystem.model.Admin;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

/** JDBC implementation for administrator records and credentials. */
public final class JdbcAdminDao implements AdminDao {

    /** {@inheritDoc} */
    @Override
    public Optional<AdminAuth> findAuthByUsername(String username) throws SQLException {
        String sql = "SELECT a.admin_id, a.username, a.full_name, a.created_at, ac.password_hash "
                + "FROM admins a JOIN admin_credentials ac ON ac.admin_id = a.admin_id "
                + "WHERE a.username = ? LIMIT 1";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    return Optional.empty();
                }
                Timestamp created = result.getTimestamp("created_at");
                Admin admin = new Admin(
                        result.getLong("admin_id"),
                        result.getString("username"),
                        result.getString("full_name"),
                        created == null ? null : created.toLocalDateTime());
                return Optional.of(new AdminAuth(admin, result.getString("password_hash")));
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public long insert(Connection connection, Admin admin) throws SQLException {
        String sql = "INSERT INTO admins (username, full_name) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, admin.getUsername());
            statement.setString(2, admin.getFullName());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Admin insert did not return an id.");
    }
}
