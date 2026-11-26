package com.groupone.bankingmanagementsystem.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens JDBC connections to the OLY BANK MySQL database.
 *
 * <p>Every DAO calls {@link #getConnection()} inside try-with-resources. The connection is never
 * shared between threads; services that need several statements pass one connection to each DAO
 * method so the work can be committed or rolled back together.</p>
 */
public final class DBConnection {

    /** Cached configuration; loaded on first use so startup errors can be handled by the UI. */
    private static DatabaseConfig config;

    /** Utility class: no instances are needed. */
    private DBConnection() {
    }

    /**
     * Opens a new JDBC connection.
     *
     * @return a connection with auto-commit enabled by default
     * @throws SQLException if MySQL is unavailable or the credentials are wrong
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (config == null) {
            config = DatabaseConfig.load();
            // JDBC 4 drivers normally register themselves, but this makes the dependency explicit.
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException exception) {
                throw new SQLException("MySQL JDBC driver was not found on the classpath.", exception);
            }
        }
        return DriverManager.getConnection(config.url(), config.user(), config.password());
    }

    /**
     * Checks that the application can reach the configured database. Used by the welcome screen to
     * show a friendly setup message before a user starts a transaction.
     *
     * @return {@code true} when a connection and a simple query succeed
     */
    public static boolean isAvailable() {
        try (Connection connection = getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1");
            return true;
        } catch (SQLException | IllegalStateException exception) {
            return false;
        }
    }

    /**
     * @return the configuration currently in use, loading it if needed
     */
    public static synchronized DatabaseConfig config() {
        if (config == null) {
            config = DatabaseConfig.load();
        }
        return config;
    }
}
