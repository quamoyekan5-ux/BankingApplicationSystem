package com.groupone.bankingmanagementsystem.service.exception;

/** Base checked exception for user-safe service errors. */
public class BankingException extends Exception {

    /**
     * Creates an exception with a message suitable for display in the UI.
     *
     * @param message user-friendly message
     */
    public BankingException(String message) {
        super(message);
    }

    /**
     * Creates an exception with a user message and a technical cause for logging.
     *
     * @param message user-friendly message
     * @param cause technical cause, never shown directly to customers
     */
    public BankingException(String message, Throwable cause) {
        super(message, cause);
    }
}
