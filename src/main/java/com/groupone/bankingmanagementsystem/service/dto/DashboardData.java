package com.groupone.bankingmanagementsystem.service.dto;

import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.Customer;

/** Fresh customer and account data used to paint the dashboard. */
public final class DashboardData {

    private final Customer customer;
    private final Account account;

    /**
     * Creates dashboard data.
     *
     * @param customer customer record
     * @param account freshly loaded account record
     */
    public DashboardData(Customer customer, Account account) {
        this.customer = customer;
        this.account = account;
    }

    /** @return customer record */
    public Customer getCustomer() {
        return customer;
    }

    /** @return account record */
    public Account getAccount() {
        return account;
    }
}
