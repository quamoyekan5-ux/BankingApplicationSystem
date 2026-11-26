package com.groupone.bankingmanagementsystem.service.dto;

import java.math.BigDecimal;

/** Result of an atomic internal transfer, including both ledger references. */
public final class TransferResult {

    private final String transferReference;
    private final String debitReference;
    private final String creditReference;
    private final String senderAccountNumber;
    private final String recipientAccountNumber;
    private final BigDecimal amount;
    private final BigDecimal senderBalanceAfter;

    /**
     * Creates a transfer result.
     *
     * @param transferReference grouping reference
     * @param debitReference sender ledger reference
     * @param creditReference recipient ledger reference
     * @param senderAccountNumber debited account
     * @param recipientAccountNumber credited account
     * @param amount transferred amount
     * @param senderBalanceAfter sender balance after commit
     */
    public TransferResult(String transferReference, String debitReference, String creditReference,
                          String senderAccountNumber, String recipientAccountNumber, BigDecimal amount,
                          BigDecimal senderBalanceAfter) {
        this.transferReference = transferReference;
        this.debitReference = debitReference;
        this.creditReference = creditReference;
        this.senderAccountNumber = senderAccountNumber;
        this.recipientAccountNumber = recipientAccountNumber;
        this.amount = amount;
        this.senderBalanceAfter = senderBalanceAfter;
    }

    /** @return grouping reference */
    public String getTransferReference() {
        return transferReference;
    }

    /** @return sender ledger reference */
    public String getDebitReference() {
        return debitReference;
    }

    /** @return recipient ledger reference */
    public String getCreditReference() {
        return creditReference;
    }

    /** @return debited account */
    public String getSenderAccountNumber() {
        return senderAccountNumber;
    }

    /** @return credited account */
    public String getRecipientAccountNumber() {
        return recipientAccountNumber;
    }

    /** @return transferred amount */
    public BigDecimal getAmount() {
        return amount;
    }

    /** @return sender balance after commit */
    public BigDecimal getSenderBalanceAfter() {
        return senderBalanceAfter;
    }
}
