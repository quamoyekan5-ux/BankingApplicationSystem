package com.groupone.bankingmanagementsystem.service.exception;

/** Thrown when an account balance cannot cover a withdrawal or transfer. */
public final class InsufficientFundsException extends BankingException {

    /** Creates the exception with the standard insufficient-balance message. */
    public InsufficientFundsException() {
        super("Insufficient balance.");
    }
}
