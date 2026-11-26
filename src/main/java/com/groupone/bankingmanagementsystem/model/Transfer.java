package com.groupone.bankingmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Groups the two ledger entries created by one internal transfer. */
public final class Transfer {

    private final long transferId;
    private final String reference;
    private final long senderAccountId;
    private final long recipientAccountId;
    private final BigDecimal amount;
    private final TransactionStatus status;
    private final LocalDateTime createdAt;

    /**
     * Creates a transfer record.
     *
     * @param transferId database primary key, or 0 before insertion
     * @param reference unique transfer reference
     * @param senderAccountId debited account primary key
     * @param recipientAccountId credited account primary key
     * @param amount transferred amount
     * @param status completion state
     * @param createdAt transfer time
     */
    public Transfer(long transferId, String reference, long senderAccountId, long recipientAccountId,
                    BigDecimal amount, TransactionStatus status, LocalDateTime createdAt) {
        this.transferId = transferId;
        this.reference = reference;
        this.senderAccountId = senderAccountId;
        this.recipientAccountId = recipientAccountId;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }

    /** @return database primary key */
    public long getTransferId() {
        return transferId;
    }

    /** @return unique transfer reference */
    public String getReference() {
        return reference;
    }

    /** @return debited account primary key */
    public long getSenderAccountId() {
        return senderAccountId;
    }

    /** @return credited account primary key */
    public long getRecipientAccountId() {
        return recipientAccountId;
    }

    /** @return transferred amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @return completion state */
    public TransactionStatus getStatus() {
        return status;
    }

    /** @return transfer time */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
