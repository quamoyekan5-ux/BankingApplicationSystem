package com.groupone.bankingmanagementsystem.service.exception;

/** Thrown when a requested account, customer or record does not exist. */
public final class NotFoundException extends BankingException {

    /**
     * Creates a not-found exception.
     *
     * @param message explanation shown to the user
     */
    public NotFoundException(String message) {
        super(message);
    }
}
