package com.groupone.bankingmanagementsystem.model;

import java.time.LocalDateTime;

/** Immutable record of a successfully authenticated customer session. */
public final class CustomerSession {

    private final Customer customer;
    private final Account account;
    private final LocalDateTime loginAt;

    /**
     * Creates a session.
     *
     * @param customer authenticated customer
     * @param account account used to log in
     * @param loginAt authentication time
     */
    public CustomerSession(Customer customer, Account account, LocalDateTime loginAt) {
        this.customer = customer;
        this.account = account;
        this.loginAt = loginAt;
    }

    /** @return authenticated customer */
    public Customer getCustomer() {
        return customer;
    }

    /** @return account used to log in */
    public Account getAccount() {
        return account;
    }

    /** @return login time */
    public LocalDateTime getLoginAt() {
        return loginAt;
    }

    /** @return logged-in account number */
    public String getAccountNumber() {
        return account.getAccountNumber();
    }

    /** @return customer display name */
    public String getCustomerName() {
        return customer.getFullName();
    }

    /**
     * Checks whether this session is allowed to access the supplied account number.
     *
     * @param accountNumber account number requested by the UI
     * @return {@code true} only for the logged-in account
     */
    public boolean owns(String accountNumber) {
        return getAccountNumber().equals(accountNumber);
    }
}
