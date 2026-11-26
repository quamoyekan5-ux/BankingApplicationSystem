package com.groupone.bankingmanagementsystem.util;

import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.model.AccountType;
import com.groupone.bankingmanagementsystem.model.CurrentAccount;
import com.groupone.bankingmanagementsystem.model.SavingsAccount;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Builds the correct {@link Account} subclass for a product type. */
public final class AccountFactory {

    /** Utility class: no instances are needed. */
    private AccountFactory() {
    }

    /**
     * Creates an account object using polymorphism: the caller receives the abstract
     * {@link Account} type and does not need to know which subclass was chosen.
     *
     * @param type product type
     * @param accountId database primary key
     * @param accountNumber generated account number
     * @param customerId owning customer primary key
     * @param balance current balance
     * @param status current status
     * @param createdAt opening time
     * @return the matching concrete account
     */
    public static Account create(AccountType type, long accountId, String accountNumber,
                                 long customerId, BigDecimal balance, AccountStatus status,
                                 LocalDateTime createdAt) {
        return switch (type) {
            case SAVINGS -> new SavingsAccount(accountId, accountNumber, customerId, balance, status, createdAt);
            case CURRENT -> new CurrentAccount(accountId, accountNumber, customerId, balance, status, createdAt);
        };
    }
}
