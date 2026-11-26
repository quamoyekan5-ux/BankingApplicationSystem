package com.groupone.bankingmanagementsystem.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Helpers for JDBC transaction cleanup. */
public final class TransactionSupport {

    /** Logger used for technical detail; messages shown to users never contain SQL text. */
    private static final Logger LOGGER = Logger.getLogger(TransactionSupport.class.getName());

    /** Utility class: no instances are needed. */
    private TransactionSupport() {
    }

    /**
     * Rolls back a failed transaction without hiding the original user-facing error.
     *
     * @param connection connection that may still have uncommitted work
     * @param cause original failure, logged for development
     */
    public static void rollbackQuietly(Connection connection, Exception cause) {
        if (connection == null) {
            return;
        }
        try {
            connection.rollback();
        } catch (SQLException rollbackFailure) {
            LOGGER.log(Level.WARNING, "Could not roll back a failed database transaction.", rollbackFailure);
        }
        if (cause != null) {
            LOGGER.log(Level.FINE, "Database transaction rolled back after a service failure.", cause);
        }
    }
}
