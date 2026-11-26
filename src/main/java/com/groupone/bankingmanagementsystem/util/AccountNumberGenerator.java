package com.groupone.bankingmanagementsystem.util;

import java.security.SecureRandom;
import java.util.function.Predicate;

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
     * Generates a number and retries while the database reports a duplicate.
     *
     * @param numberExists predicate that checks the database for an existing account number
     * @return a number that passed the uniqueness check
     * @throws IllegalStateException if no free number is found after 100 attempts
     */
    public static String generateUnique(Predicate<String> numberExists) {
        for (int attempt = 0; attempt < 100; attempt++) {
            String candidate = generate();
            if (!numberExists.test(candidate)) {
                return candidate;
            }
        }
        throw new IllegalStateException("Unable to generate a unique account number. Please retry.");
    }
}
