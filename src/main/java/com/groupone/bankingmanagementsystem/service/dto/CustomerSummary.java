package com.groupone.bankingmanagementsystem.service.dto;

import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.model.AccountType;
import java.math.BigDecimal;

/** One row in the administrator's customer table. */
public final class CustomerSummary {

    private final long customerId;
    private final String name;
    private final String accountNumber;
    private final AccountType accountType;
    private final BigDecimal balance;
    private final AccountStatus status;
    private final String email;
    private final String phone;

    /**
     * Creates a summary row.
     *
     * @param customerId customer primary key
     * @param name full name
     * @param accountNumber account number
     * @param accountType product type
     * @param balance current balance
     * @param status current status
     * @param email e-mail address
     * @param phone phone number
     */
    public CustomerSummary(long customerId, String name, String accountNumber, AccountType accountType,
                           BigDecimal balance, AccountStatus status, String email, String phone) {
        this.customerId = customerId;
        this.name = name;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
        this.email = email;
        this.phone = phone;
    }

    /** @return customer primary key */
    public long getCustomerId() {
        return customerId;
    }

    /** @return full name */
    public String getName() {
        return name;
    }

    /** @return account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @return product type */
    public AccountType getAccountType() {
        return accountType;
    }

    /** @return current balance */
    public BigDecimal getBalance() {
        return balance;
    }

    /** @return current status */
    public AccountStatus getStatus() {
        return status;
    }

    /** @return e-mail address */
    public String getEmail() {
        return email;
    }

    /** @return phone number */
    public String getPhone() {
        return phone;
    }
}
