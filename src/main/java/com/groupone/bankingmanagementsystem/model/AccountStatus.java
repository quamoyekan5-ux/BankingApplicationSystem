package com.groupone.bankingmanagementsystem.model;

/** Administrative state of an account. */
public enum AccountStatus {
    /** The customer may transact. */
    ACTIVE,
    /** The account is frozen by an administrator. */
    DISABLED;

    /**
     * Converts a database value into an enum.
     *
     * @param value stored status
     * @return matching enum value
     */
    public static AccountStatus fromDatabase(String value) {
        return AccountStatus.valueOf(value.trim().toUpperCase());
    }
}
