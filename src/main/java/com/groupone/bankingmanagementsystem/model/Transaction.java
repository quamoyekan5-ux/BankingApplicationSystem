package com.groupone.bankingmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** A single ledger entry for a deposit, withdrawal or one side of a transfer. */
public final class Transaction {

    private final long transactionId;
    private final String reference;
    private final long accountId;
    private final TransactionType type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private final TransactionStatus status;
    private final String relatedAccountNumber;
    private final String description;
    private final LocalDateTime createdAt;

    /**
     * Creates a transaction record.
     *
     * @param transactionId database primary key, or 0 before insertion
     * @param reference unique transaction reference shown on receipts
     * @param accountId account that owns this ledger entry
     * @param type deposit/withdrawal/transfer direction
     * @param amount positive amount
     * @param balanceAfter balance after the entry was applied
     * @param status completion state
     * @param relatedAccountNumber other party for transfers, otherwise {@code null}
     * @param description optional note
     * @param createdAt entry time
     */
    public Transaction(long transactionId, String reference, long accountId, TransactionType type,
                       BigDecimal amount, BigDecimal balanceAfter, TransactionStatus status,
                       String relatedAccountNumber, String description, LocalDateTime createdAt) {
        this.transactionId = transactionId;
        this.reference = reference;
        this.accountId = accountId;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.status = status;
        this.relatedAccountNumber = relatedAccountNumber;
        this.description = description;
        this.createdAt = createdAt;
    }

    /** @return database primary key */
    public long getTransactionId() {
        return transactionId;
    }

    /** @return unique reference */
    public String getReference() {
        return reference;
    }

    /** @return owning account primary key */
    public long getAccountId() {
        return accountId;
    }

    /** @return transaction type */
    public TransactionType getType() {
        return type;
    }

    /** @return amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @return balance after this entry */
    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }

    /** @return completion state */
    public TransactionStatus getStatus() {
        return status;
    }

    /** @return other party account number for transfers, or {@code null} */
    public String getRelatedAccountNumber() {
        return relatedAccountNumber;
    }

    /** @return optional description */
    public String getDescription() {
        return description;
    }

    /** @return entry time */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
