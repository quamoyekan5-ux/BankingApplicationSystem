package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.TransactionDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcTransactionDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.service.exception.AuthenticationException;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.service.exception.NotFoundException;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import java.sql.SQLException;
import java.util.List;

/** Reads transaction history for customers and administrators (FR09/admin FR05). */
public final class TransactionService {

    private final AccountDao accountDao;
    private final TransactionDao transactionDao;

    /** Creates the service with the default JDBC DAOs. */
    public TransactionService() {
        this(new JdbcAccountDao(), new JdbcTransactionDao());
    }

    /**
     * Creates the service with injected DAOs for testing.
     *
     * @param accountDao account data access
     * @param transactionDao ledger data access
     */
    public TransactionService(AccountDao accountDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.transactionDao = transactionDao;
    }

    /**
     * Returns the logged-in customer's history, newest first.
     *
     * @param session active customer session
     * @return ledger entries for that account only
     * @throws BankingException on permission or database failure
     */
    public List<Transaction> getCustomerHistory(CustomerSession session) throws BankingException {
        if (session == null) {
            throw new AuthenticationException("Please log in first.");
        }
        String accountNumber;
        try {
            accountNumber = InputValidator.requireAccountNumber(session.getAccountNumber());
        } catch (IllegalArgumentException exception) {
            throw new BankingException("The logged-in account number is invalid.");
        }
        ServiceGuard.requireOwnAccount(session, accountNumber);

        try {
            Account account = accountDao.findByAccountNumber(accountNumber)
                    .orElseThrow(() -> new NotFoundException("Account not found."));
            return transactionDao.findByAccountId(account.getAccountId());
        } catch (SQLException exception) {
            throw new BankingException("Unable to load transaction history. Please try again.", exception);
        }
    }

    /**
     * Returns recent system-wide ledger entries for the admin review screen.
     *
     * @param session active admin session
     * @param limit maximum rows to return
     * @return latest transactions
     * @throws BankingException on permission or database failure
     */
    public List<Transaction> getAllTransactions(AdminSession session, int limit) throws BankingException {
        ServiceGuard.requireAdmin(session);
        try {
            return transactionDao.findAll(Math.max(1, Math.min(limit, 1000)));
        } catch (SQLException exception) {
            throw new BankingException("Unable to load transactions. Please try again.", exception);
        }
    }
}
