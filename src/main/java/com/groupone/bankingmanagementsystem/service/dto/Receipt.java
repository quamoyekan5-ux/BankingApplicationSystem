package com.groupone.bankingmanagementsystem.service.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Receipt data returned after a deposit or withdrawal. */
public final class Receipt {

    private final String reference;
    private final String title;
    private final String accountNumber;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final LocalDateTime completedAt;

    /**
     * Creates a receipt.
     *
     * @param reference transaction reference
     * @param title display title such as "Deposit successful"
     * @param accountNumber affected account
     * @param amount transaction amount
     * @param balanceAfter balance after commit
     * @param completedAt completion time
     */
    public Receipt(String reference, String title, String accountNumber, BigDecimal amount,
                   BigDecimal balanceAfter, LocalDateTime completedAt) {
        this.reference = reference;
        this.title = title;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.completedAt = completedAt;
    }

    /** @return transaction reference */
    public String getReference() {
        return reference;
    }

    /** @return display title */
    public String getTitle() {
        return title;
    }

    /** @return affected account */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @return transaction amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @return balance after commit */
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    /** @return completion time */
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
}
