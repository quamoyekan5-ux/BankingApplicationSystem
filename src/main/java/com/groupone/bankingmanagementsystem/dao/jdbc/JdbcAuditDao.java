package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.AuditDao;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** JDBC implementation for the account-status audit trail. */
public final class JdbcAuditDao implements AuditDao {

    /** {@inheritDoc} */
    @Override
    public void recordStatusChange(Connection connection, long accountId, long adminId,
                                   AccountStatus oldStatus, AccountStatus newStatus) throws SQLException {
        String sql = "INSERT INTO account_status_changes "
                + "(account_id, admin_id, old_status, new_status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountId);
            statement.setLong(2, adminId);
            statement.setString(3, oldStatus.name());
            statement.setString(4, newStatus.name());
            statement.executeUpdate();
        }
    }
}
