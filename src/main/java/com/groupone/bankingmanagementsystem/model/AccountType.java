package com.groupone.bankingmanagementsystem.model;

/** Account products offered by the simulation. */
public enum AccountType {
    /** Savings account. */
    SAVINGS,
    /** Current account. */
    CURRENT;

    /**
     * Converts a database value into an enum, accepting case differences.
     *
     * @param value stored account type
     * @return matching enum value
     * @throws IllegalArgumentException if the value is unknown
     */
    public static AccountType fromDatabase(String value) {
        return AccountType.valueOf(value.trim().toUpperCase());
    }

    /**
     * @return a friendly label for combo boxes and receipts
     */
    public String displayName() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
