package com.groupone.bankingmanagementsystem.model;

/** Direction and cause of a ledger entry. */
public enum TransactionType {
    /** Cash/transfer simulation into an account. */
    DEPOSIT,
    /** Cash simulation out of an account. */
    WITHDRAWAL,
    /** Money received from another OLY BANK account. */
    TRANSFER_IN,
    /** Money sent to another OLY BANK account. */
    TRANSFER_OUT;

    /**
     * Converts a database value into an enum.
     *
     * @param value stored transaction type
     * @return matching enum value
     */
    public static TransactionType fromDatabase(String value) {
        return TransactionType.valueOf(value.trim().toUpperCase());
    }
}
