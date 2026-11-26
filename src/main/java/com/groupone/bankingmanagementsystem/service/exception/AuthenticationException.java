package com.groupone.bankingmanagementsystem.service.exception;

/** Thrown when login credentials are invalid or an account cannot be used. */
public final class AuthenticationException extends BankingException {

    /**
     * Creates an authentication exception.
     *
     * @param message explanation shown to the user
     */
    public AuthenticationException(String message) {
        super(message);
    }
}
