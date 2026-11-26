package com.groupone.bankingmanagementsystem.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads database connection settings from a local file or environment variables.
 *
 * <p>Loading order:</p>
 * <ol>
 *   <li>Environment variables {@code DB_URL}, {@code DB_USER}, {@code DB_PASSWORD}.</li>
 *   <li>An explicit file named by the system property {@code db.config}.</li>
 *   <li>The classpath resource {@code db.properties}.</li>
 * </ol>
 *
 * <p>Environment variables win so deployment machines do not need to change source files. The
 * actual {@code db.properties} file is Git-ignored; only {@code db.properties.example} is committed.</p>
 */
public final class DatabaseConfig {

    /** Default database URL used when only a user/password is configured. */
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/banking_management_system"
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates an immutable configuration object.
     *
     * @param url JDBC URL
     * @param user database user
     * @param password database password (may be empty for a local test account)
     */
    private DatabaseConfig(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Loads database settings from the environment and/or properties file.
     *
     * @return a populated configuration
     * @throws IllegalStateException if no database user could be found
     */
    public static DatabaseConfig load() {
        Properties properties = loadPropertiesFile();

        String url = firstNonBlank(System.getenv("DB_URL"), properties.getProperty("db.url"), DEFAULT_URL);
        String user = firstNonBlank(System.getenv("DB_USER"), properties.getProperty("db.user"), null);
        String password = firstNonBlank(System.getenv("DB_PASSWORD"), properties.getProperty("db.password"), "");

        if (user == null || user.isBlank()) {
            throw new IllegalStateException(
                    "Database user is not configured. Copy src/main/resources/db.properties.example "
                    + "to db.properties, or set DB_USER/DB_PASSWORD environment variables.");
        }

        return new DatabaseConfig(url, user, password);
    }

    /**
     * Reads the optional properties file. A missing file is fine because environment variables may
     * be used instead.
     *
     * @return loaded properties, or an empty set if no file was found
     */
    private static Properties loadPropertiesFile() {
        Properties properties = new Properties();
        String explicitPath = System.getProperty("db.config");

        try (InputStream stream = openPropertiesStream(explicitPath)) {
            if (stream != null) {
                properties.load(stream);
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Could not read the database configuration file: " + exception.getMessage(), exception);
        }

        return properties;
    }

    /**
     * Opens the configuration stream from an explicit path or the classpath.
     *
     * @param explicitPath optional path from the {@code db.config} system property
     * @return an input stream, or {@code null} if no configuration file exists
     * @throws IOException if the explicit file exists but cannot be opened
     */
    private static InputStream openPropertiesStream(String explicitPath) throws IOException {
        if (explicitPath != null && !explicitPath.isBlank()) {
            Path path = Path.of(explicitPath);
            return Files.isRegularFile(path) ? Files.newInputStream(path) : null;
        }
        return DatabaseConfig.class.getClassLoader().getResourceAsStream("db.properties");
    }

    /**
     * Returns the first non-blank value from the supplied candidates.
     *
     * @param candidates values in priority order
     * @return the first usable value, or the final candidate (which may be {@code null})
     */
    private static String firstNonBlank(String... candidates) {
        String fallback = null;
        for (String candidate : candidates) {
            if (candidate != null && !candidate.isBlank()) {
                return candidate;
            }
            fallback = candidate;
        }
        return fallback;
    }

    /**
     * @return the JDBC URL
     */
    public String url() {
        return url;
    }

    /**
     * @return the database user name
     */
    public String user() {
        return user;
    }

    /**
     * @return the database password
     */
    public String password() {
        return password;
    }
}
