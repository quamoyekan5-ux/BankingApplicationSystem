package com.groupone.bankingmanagementsystem.util;

import java.security.SecureRandom;
import java.sql.SQLException;

/**
 * Generates the unique 10-digit account numbers required by FR02.
 *
 * <p>A random value is used instead of a simple counter so demonstration account numbers are not
 * easy to guess. Uniqueness is still checked against the database before saving.</p>
 */
public final class AccountNumberGenerator {

    /** First digit of a generated number; leading zeroes are avoided. */
    private static final long FIRST = 1_000_000_000L;

    /** Count of possible 10-digit values from 1,000,000,000 to 9,999,999,999. */
    private static final long RANGE = 9_000_000_000L;

    /** Cryptographically strong random source. */
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Utility class: no instances are needed. */
    private AccountNumberGenerator() {
    }

    /**
     * Generates one candidate account number.
     *
     * @return a 10-digit numeric string
     */
    public static String generate() {
        return Long.toString(FIRST + RANDOM.nextLong(RANGE));
    }

    /**
     * Checks whether a generated candidate is already stored.
     *
     * <p>This custom functional interface allows DAO methods that throw {@link SQLException} to be
     * passed directly to {@link #generateUnique(ExistenceCheck)}.</p>
     */
    @FunctionalInterface
    public interface ExistenceCheck {

        /**
         * Checks for a duplicate.
         *
         * @param candidate generated account number
         * @return {@code true} if the number already exists
         * @throws SQLException on database failure
         */
        boolean exists(String candidate) throws SQLException;
    }

    /**
     * Generates a number and retries while the database reports a duplicate.
     *
     * @param numberExists check that queries the database for an existing account number
     * @return a number that passed the uniqueness check
     * @throws SQLException if the duplicate check cannot reach the database
     * @throws IllegalStateException if no free number is found after 100 attempts
     */
    public static String generateUnique(ExistenceCheck numberExists) throws SQLException {
        for (int attempt = 0; attempt < 100; attempt++) {
            String candidate = generate();
            if (!numberExists.exists(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique account number. Please retry.");
    }
}
