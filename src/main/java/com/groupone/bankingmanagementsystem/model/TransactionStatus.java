package com.groupone.bankingmanagementsystem.model;

/** Outcome state of a ledger entry. */
public enum TransactionStatus {
    /** The entry was committed successfully. */
    COMPLETED,
    /** The entry was recorded as failed for audit purposes. */
    FAILED;

    /**
     * Converts a database value into an enum.
     *
     * @param value stored status
     * @return matching enum value
     */
    public static TransactionStatus fromDatabase(String value) {
        return TransactionStatus.valueOf(value.trim().toUpperCase());
    }
}
