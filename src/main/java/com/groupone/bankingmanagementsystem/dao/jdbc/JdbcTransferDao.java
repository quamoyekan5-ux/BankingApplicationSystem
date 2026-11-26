package com.groupone.bankingmanagementsystem.dao.jdbc;

import com.groupone.bankingmanagementsystem.dao.TransferDao;
import com.groupone.bankingmanagementsystem.model.Transfer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/** JDBC implementation for transfer header records. */
public final class JdbcTransferDao implements TransferDao {

    /** {@inheritDoc} */
    @Override
    public void insert(Connection connection, Transfer transfer) throws SQLException {
        String sql = "INSERT INTO transfers "
                + "(reference, sender_account_id, recipient_account_id, amount, status) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transfer.getReference());
            statement.setLong(2, transfer.getSenderAccountId());
            statement.setLong(3, transfer.getRecipientAccountId());
            statement.setBigDecimal(4, transfer.getAmount());
            statement.setString(5, transfer.getStatus().name());
            statement.executeUpdate();
        }
    }
}
