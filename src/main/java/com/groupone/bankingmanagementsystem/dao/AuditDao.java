package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.AccountStatus;
import java.sql.Connection;
import java.sql.SQLException;

/** Data-access contract for administrator account-status audit records. */
public interface AuditDao {

    /**
     * Records an account status change in the same transaction as the account update.
     *
     * @param connection transaction connection
     * @param accountId account primary key
     * @param adminId administrator primary key
     * @param oldStatus previous status
     * @param newStatus new status
     */
    void recordStatusChange(Connection connection, long accountId, long adminId,
                            AccountStatus oldStatus, AccountStatus newStatus) throws SQLException;
}
