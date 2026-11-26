package com.groupone.bankingmanagementsystem.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Abstract base class for a bank account.
 *
 * <p>Abstraction: callers use this type without knowing the concrete product. Encapsulation:
 * balance changes go through {@link #credit(BigDecimal)} and {@link #debit(BigDecimal)}.
 * Polymorphism: {@link #getProductDescription()} and {@link #supportsChequeBook()} are implemented
 * differently by {@link SavingsAccount} and {@link CurrentAccount}.</p>
 *
 * <p>Important: the database is the source of truth. Service methods update the balance in SQL
 * inside a transaction; these methods only keep an already-loaded object in sync after a successful
 * commit.</p>
 */
public abstract class Account {

    private final long accountId;
    private final String accountNumber;
    private final long customerId;
    private final AccountType type;
    private BigDecimal balance;
    private AccountStatus status;
    private final LocalDateTime createdAt;

    /**
     * Creates an account.
     *
     * @param accountId database primary key
     * @param accountNumber unique generated 10-digit number
     * @param customerId owning customer primary key
     * @param type product type
     * @param balance current balance
     * @param status current status
     * @param createdAt opening time
     */
    protected Account(long accountId, String accountNumber, long customerId, AccountType type,
                      BigDecimal balance, AccountStatus status, LocalDateTime createdAt) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.type = type;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    /** @return database primary key */
    public long getAccountId() {
        return accountId;
    }

    /** @return generated account number */
    public String getAccountNumber() {
        return accountNumber;
    }

    /** @return owning customer primary key */
    public long getCustomerId() {
        return customerId;
    }

    /** @return product type */
    public AccountType getType() {
        return type;
    }

    /** @return current balance */
    public BigDecimal getBalance() {
        return balance;
    }

    /** @return current administrative status */
    public AccountStatus getStatus() {
        return status;
    }

    /** @return opening time */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * @return {@code true} when the account is allowed to transact
     */
    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    /**
     * Checks the available balance without changing anything.
     *
     * @param amount amount to test
     * @return {@code true} when the account can afford the amount
     */
    public boolean hasSufficientFunds(BigDecimal amount) {
        return amount != null && amount.signum() > 0 && balance.compareTo(amount) >= 0;
    }

    /**
     * Adds money to the in-memory balance after the database commit succeeds.
     *
     * @param amount positive amount
     * @throws IllegalArgumentException if the amount is not positive
     */
    public void credit(BigDecimal amount) {
        requirePositive(amount);
        balance = balance.add(amount);
    }

    /**
     * Removes money from the in-memory balance after the database commit succeeds.
     *
     * @param amount positive amount
     * @throws IllegalArgumentException if the amount is not positive or exceeds the balance
     */
    public void debit(BigDecimal amount) {
        requirePositive(amount);
        if (!hasSufficientFunds(amount)) {
            throw new IllegalArgumentException("Insufficient balance.");
        }
        balance = balance.subtract(amount);
    }

    /**
     * Updates the in-memory status after an administrator changes it in the database.
     *
     * @param status new status
     */
    public void setStatus(AccountStatus status) {
        this.status = status;
    }

    /**
     * Product description displayed on dashboards and receipts. Concrete account types override
     * this method, demonstrating polymorphism.
     *
     * @return human-readable product description
     */
    public abstract String getProductDescription();

    /**
     * Whether this product can issue cheque books. This is a product capability only; no real
     * cheque-book service is part of the MVP.
     *
     * @return {@code true} for account types that support the capability
     */
    public abstract boolean supportsChequeBook();

    /**
     * Shared validation used by {@link #credit(BigDecimal)} and {@link #debit(BigDecimal)}.
     *
     * @param amount amount to check
     */
    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }
}
