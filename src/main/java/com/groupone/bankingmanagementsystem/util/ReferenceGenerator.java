package com.groupone.bankingmanagementsystem.util;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Creates human-readable references such as {@code TXN-20261007-482193}. */
public final class ReferenceGenerator {

    /** Date portion format from the PRD example. */
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyyMMdd", Locale.ROOT);

    /** Random source for the suffix. */
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Utility class: no instances are needed. */
    private ReferenceGenerator() {
    }

    /**
     * Creates a transaction reference.
     *
     * @return unique-looking transaction reference
     */
    public static String transactionReference() {
        return build("TXN");
    }

    /**
     * Creates a transfer reference.
     *
     * @return unique-looking transfer reference
     */
    public static String transferReference() {
        return build("TRF");
    }

    /**
     * Builds a reference with a date and six random digits. The database UNIQUE constraint is the
     * final guarantee against duplicates.
     *
     * @param prefix prefix such as TXN or TRF
     * @return generated reference
     */
    private static String build(String prefix) {
        int suffix = RANDOM.nextInt(1_000_000);
        return prefix + "-" + LocalDate.now().format(DATE) + String.format(Locale.ROOT, "-%06d", suffix);
    }
}
