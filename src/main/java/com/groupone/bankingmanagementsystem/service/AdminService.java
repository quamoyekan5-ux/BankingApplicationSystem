package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.AuditDao;
import com.groupone.bankingmanagementsystem.dao.CustomerDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAuditDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCustomerDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.model.Customer;
import com.groupone.bankingmanagementsystem.service.dto.CustomerSummary;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.service.exception.NotFoundException;
import com.groupone.bankingmanagementsystem.service.exception.ValidationException;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Administrator operations: customer review, search, status control and profile edits. */
public final class AdminService {

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final AuditDao auditDao;

    /** Creates the service with the default JDBC DAOs. */
    public AdminService() {
        this(new JdbcCustomerDao(), new JdbcAccountDao(), new JdbcAuditDao());
    }

    /**
     * Creates the service with injected DAOs for testing.
     *
     * @param customerDao customer data access
     * @param accountDao account data access
     * @param auditDao status-change audit data access
     */
    public AdminService(CustomerDao customerDao, AccountDao accountDao, AuditDao auditDao) {
        this.customerDao = customerDao;
        this.accountDao = accountDao;
        this.auditDao = auditDao;
    }

    /**
     * Lists every customer/account pair for the admin table.
     *
     * @param session active admin session
     * @return customer summaries
     * @throws BankingException on permission or database failure
     */
    public List<CustomerSummary> listCustomers(AdminSession session) throws BankingException {
        ServiceGuard.requireAdmin(session);
        try {
            return toSummaries(customerDao.findAll());
        } catch (SQLException exception) {
            throw new BankingException("Unable to load customers. Please try again.", exception);
        }
    }

    /**
     * Searches customers by name, e-mail, phone or account number.
     *
     * @param session active admin session
     * @param term search text
     * @return matching customer summaries
     * @throws BankingException on permission or database failure
     */
    public List<CustomerSummary> searchCustomers(AdminSession session, String term) throws BankingException {
        ServiceGuard.requireAdmin(session);
        try {
            return toSummaries(customerDao.search(term));
        } catch (SQLException exception) {
            throw new BankingException("Unable to search customers. Please try again.", exception);
        }
    }

    /**
     * Enables or disables an account and writes an audit row in the same transaction.
     *
     * @param session active admin session
     * @param accountNumber account to change
     * @param status new status
     * @return the updated account
     * @throws BankingException on validation, permission or database failure
     */
    public Account setAccountStatus(AdminSession session, String accountNumber, AccountStatus status)
            throws BankingException {
        ServiceGuard.requireAdmin(session);
        final String number;
        try {
            number = InputValidator.requireAccountNumber(accountNumber);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }
        if (status == null) {
            throw new ValidationException("Select a valid account status.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account = accountDao.findForUpdate(connection, number)
                        .orElseThrow(() -> new NotFoundException("Account not found."));
                AccountStatus oldStatus = account.getStatus();

                if (oldStatus != status) {
                    if (!accountDao.updateStatus(connection, account.getAccountId(), status)) {
                        throw new BankingException("Unable to change account status. Please try again.");
                    }
                    auditDao.recordStatusChange(connection, account.getAccountId(),
                            session.getAdmin().getId(), oldStatus, status);
                }
                connection.commit();
                account.setStatus(status);
                return account;
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to change account status. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the status change. Please try again.", exception);
        }
    }

    /**
     * Updates allowed customer profile fields from the admin screen.
     *
     * @param session active admin session
     * @param accountNumber account whose customer should be updated
     * @param phone new phone
     * @param email new e-mail
     * @param address new address
     * @param occupation new occupation
     * @return the updated customer
     * @throws BankingException on validation, permission or database failure
     */
    public Customer updateCustomerProfile(AdminSession session, String accountNumber, String phone,
                                          String email, String address, String occupation)
            throws BankingException {
        ServiceGuard.requireAdmin(session);
        final String number;
        final String validPhone;
        final String validEmail;
        final String validAddress;
        final String validOccupation;
        try {
            number = InputValidator.requireAccountNumber(accountNumber);
            validPhone = InputValidator.requirePhone(phone);
            validEmail = InputValidator.requireEmail(email);
            validAddress = InputValidator.requireText(address, "Address", 255);
            validOccupation = InputValidator.optionalText(occupation, "Occupation", 100);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        try {
            Account account = accountDao.findByAccountNumber(number)
                    .orElseThrow(() -> new NotFoundException("Account not found."));
            Customer customer = customerDao.findById(account.getCustomerId())
                    .orElseThrow(() -> new NotFoundException("Customer not found."));

            customerDao.findByEmail(validEmail).ifPresent(other -> {
                if (other.getId() != customer.getId()) {
                    throw new IllegalArgumentException("That email is already registered.");
                }
            });
            customerDao.findByPhone(validPhone).ifPresent(other -> {
                if (other.getId() != customer.getId()) {
                    throw new IllegalArgumentException("That phone number is already registered.");
                }
            });

            customer.updateProfile(validPhone, validEmail, validAddress, validOccupation);
            try (Connection connection = DBConnection.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    if (!customerDao.updateProfile(connection, customer)) {
                        throw new BankingException("Unable to update the customer. Please try again.");
                    }
                    connection.commit();
                    return customer;
                } catch (BankingException exception) {
                    TransactionSupport.rollbackQuietly(connection, exception);
                    throw exception;
                } catch (SQLException exception) {
                    TransactionSupport.rollbackQuietly(connection, exception);
                    throw new BankingException("Unable to update the customer. Please try again.", exception);
                }
            }
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        } catch (SQLException exception) {
            throw new BankingException("Unable to update the customer. Please try again.", exception);
        }
    }

    /**
     * Converts customer records into table rows, adding each owned account.
     *
     * @param customers customers from the DAO
     * @return admin table rows
     */
    private List<CustomerSummary> toSummaries(List<Customer> customers) throws SQLException {
        List<CustomerSummary> summaries = new ArrayList<>();
        for (Customer customer : customers) {
            for (Account account : accountDao.findByCustomerId(customer.getId())) {
                summaries.add(new CustomerSummary(
                        customer.getId(),
                        customer.getFullName(),
                        account.getAccountNumber(),
                        account.getType(),
                        account.getBalance(),
                        account.getStatus(),
                        customer.getEmail(),
                        customer.getPhone()));
            }
        }
        return summaries;
    }
}
