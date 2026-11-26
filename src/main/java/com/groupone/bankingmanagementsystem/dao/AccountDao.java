package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/** Data-access contract for account records and balance updates. */
public interface AccountDao {

    /**
     * Inserts an account using the supplied connection.
     *
     * @param connection active JDBC connection
     * @param account account to save
     * @return generated account id
     */
    long insert(Connection connection, Account account) throws SQLException;

    /** @return account with the given number, if present */
    Optional<Account> findByAccountNumber(String accountNumber) throws SQLException;

    /**
     * Reads an account and locks its row with {@code SELECT ... FOR UPDATE}.
     * Used by transfer processing to prevent concurrent balance changes.
     *
     * @param connection transaction connection
     * @param accountNumber account to lock
     * @return locked account, if present
     */
    Optional<Account> findForUpdate(Connection connection, String accountNumber) throws SQLException;

    /** @return all accounts */
    List<Account> findAll() throws SQLException;

    /** @return accounts owned by a customer */
    List<Account> findByCustomerId(long customerId) throws SQLException;

    /**
     * Replaces a balance. Used for single-account operations inside a transaction.
     *
     * @param connection transaction connection
     * @param accountId account primary key
     * @param balance new balance
     * @return {@code true} when a row was updated
     */
    boolean updateBalance(Connection connection, long accountId, BigDecimal balance) throws SQLException;

    /**
     * Debits in SQL only when the current balance is sufficient. The database remains the source
     * of truth and the conditional update is atomic.
     *
     * @param connection transaction connection
     * @param accountId account primary key
     * @param amount amount to remove
     * @return {@code true} when the debit was applied
     */
    boolean debitIfSufficient(Connection connection, long accountId, BigDecimal amount) throws SQLException;

    /**
     * Credits an account in SQL.
     *
     * @param connection transaction connection
     * @param accountId account primary key
     * @param amount amount to add
     * @return {@code true} when the credit was applied
     */
    boolean credit(Connection connection, long accountId, BigDecimal amount) throws SQLException;

    /**
     * Changes the administrative status.
     *
     * @param connection transaction connection
     * @param accountId account primary key
     * @param status new status
     * @return {@code true} when a row was updated
     */
    boolean updateStatus(Connection connection, long accountId, AccountStatus status) throws SQLException;

    /**
     * Checks whether an account number is already used.
     *
     * @param accountNumber candidate number
     * @return {@code true} when the number exists
     */
    boolean exists(String accountNumber) throws SQLException;
}
