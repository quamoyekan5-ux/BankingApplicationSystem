package com.groupone.bankingmanagementsystem.dao;

import com.groupone.bankingmanagementsystem.model.Transaction;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/** Data-access contract for the transaction ledger. */
public interface TransactionDao {

    /**
     * Inserts a ledger entry using the supplied connection.
     *
     * @param connection transaction connection
     * @param transaction entry to save
     */
    void insert(Connection connection, Transaction transaction) throws SQLException;

    /**
     * Reads one account's history, newest first.
     *
     * @param accountId account primary key
     * @return ledger entries
     */
    List<Transaction> findByAccountId(long accountId) throws SQLException;

    /**
     * Reads system-wide transactions for the admin review screen.
     *
     * @param limit maximum rows to return
     * @return latest ledger entries
     */
    List<Transaction> findAll(int limit) throws SQLException;
}
