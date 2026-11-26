package com.groupone.bankingmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Current account product for frequent transactions and future cheque-book support. */
public final class CurrentAccount extends Account {

    /**
     * Creates a current account.
     *
     * @param accountId database primary key
     * @param accountNumber generated account number
     * @param customerId owning customer primary key
     * @param balance current balance
     * @param status current status
     * @param createdAt opening time
     */
    public CurrentAccount(long accountId, String accountNumber, long customerId, BigDecimal balance,
                          AccountStatus status, LocalDateTime createdAt) {
        super(accountId, accountNumber, customerId, AccountType.CURRENT, balance, status, createdAt);
    }

    /** {@inheritDoc} */
    @Override
    public String getProductDescription() {
        return "Current account - built for frequent transactions";
    }

    /** {@inheritDoc} */
    @Override
    public boolean supportsChequeBook() {
        return true;
    }
}
