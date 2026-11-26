package com.groupone.bankingmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Savings product: encouraged for regular deposits, without cheque-book facilities. */
public final class SavingsAccount extends Account {

    /**
     * Creates a savings account.
     *
     * @param accountId database primary key
     * @param accountNumber generated account number
     * @param customerId owning customer primary key
     * @param balance current balance
     * @param status current status
     * @param createdAt opening time
     */
    public SavingsAccount(long accountId, String accountNumber, long customerId, BigDecimal balance,
                          AccountStatus status, LocalDateTime createdAt) {
        super(accountId, accountNumber, customerId, AccountType.SAVINGS, balance, status, createdAt);
    }

    /** {@inheritDoc} */
    @Override
    public String getProductDescription() {
        return "Savings account - built for regular deposits";
    }

    /** {@inheritDoc} */
    @Override
    public boolean supportsChequeBook() {
        return false;
    }
}
