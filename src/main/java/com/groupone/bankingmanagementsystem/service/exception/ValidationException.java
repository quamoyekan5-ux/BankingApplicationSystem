package com.groupone.bankingmanagementsystem.service.exception;

/** Thrown when user input fails a business validation rule. */
public final class ValidationException extends BankingException {

    /**
     * Creates a validation exception.
     *
     * @param message explanation shown to the user
     */
    public ValidationException(String message) {
        super(message);
    }
}
