package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.AdminAuth;
import com.groupone.bankingmanagementsystem.dao.AdminDao;
import com.groupone.bankingmanagementsystem.dao.CredentialDao;
import com.groupone.bankingmanagementsystem.dao.CustomerDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAdminDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCredentialDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCustomerDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.model.Customer;
import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.exception.AuthenticationException;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.service.exception.NotFoundException;
import com.groupone.bankingmanagementsystem.service.exception.ValidationException;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import com.groupone.bankingmanagementsystem.util.PasswordHasher;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Authenticates customers by account number/PIN and administrators by username/password. */
public final class AuthService {

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final CredentialDao credentialDao;
    private final AdminDao adminDao;

    /** Creates the service with the default JDBC data-access implementations. */
    public AuthService() {
        this(new JdbcCustomerDao(), new JdbcAccountDao(), new JdbcCredentialDao(), new JdbcAdminDao());
    }

    /**
     * Creates the service with injected DAOs. This constructor supports unit testing without MySQL.
     *
     * @param customerDao customer data access
     * @param accountDao account data access
     * @param credentialDao credential data access
     * @param adminDao administrator data access
     */
    public AuthService(CustomerDao customerDao, AccountDao accountDao,
                       CredentialDao credentialDao, AdminDao adminDao) {
        this.customerDao = customerDao;
        this.accountDao = accountDao;
        this.credentialDao = credentialDao;
        this.adminDao = adminDao;
    }

    /**
     * Logs in a customer.
     *
     * <p>Bad account numbers and bad PINs intentionally produce the same message so the screen does
     * not reveal which value was wrong.</p>
     *
     * @param accountNumber login account number
     * @param pin 4-digit PIN
     * @return an authenticated session
     * @throws BankingException when validation, authentication or database access fails
     */
    public CustomerSession loginCustomer(String accountNumber, String pin) throws BankingException {
        final String number;
        final String enteredPin;
        try {
            number = InputValidator.requireAccountNumber(accountNumber);
            enteredPin = InputValidator.requirePin(pin);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        try {
            Account account = accountDao.findByAccountNumber(number)
                    .orElseThrow(() -> new AuthenticationException("Invalid account number or PIN."));

            if (!account.isActive()) {
                throw new AuthenticationException("This account is disabled. Contact an administrator.");
            }

            String storedHash = credentialDao.findHashByAccountNumber(number)
                    .orElseThrow(() -> new AuthenticationException("Invalid account number or PIN."));

            if (!PasswordHasher.verify(enteredPin, storedHash)) {
                throw new AuthenticationException("Invalid account number or PIN.");
            }

            Customer customer = customerDao.findById(account.getCustomerId())
                    .orElseThrow(() -> new NotFoundException("Account details could not be loaded."));

            return new CustomerSession(customer, account, LocalDateTime.now());
        } catch (SQLException exception) {
            throw new BankingException("Unable to complete login. Please try again.", exception);
        }
    }

    /**
     * Logs in an administrator.
     *
     * @param username admin username
     * @param password admin password
     * @return an authenticated admin session
     * @throws BankingException when validation, authentication or database access fails
     */
    public AdminSession loginAdmin(String username, String password) throws BankingException {
        final String name;
        final String enteredPassword;
        try {
            name = InputValidator.requireText(username, "Username", 50);
            enteredPassword = InputValidator.requireText(password, "Password", 255);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        try {
            AdminAuth stored = adminDao.findAuthByUsername(name)
                    .orElseThrow(() -> new AuthenticationException("Invalid username or password."));

            if (!PasswordHasher.verify(enteredPassword, stored.getPasswordHash())) {
                throw new AuthenticationException("Invalid username or password.");
            }
            return new AdminSession(stored.getAdmin(), LocalDateTime.now());
        } catch (SQLException exception) {
            throw new BankingException("Unable to complete login. Please try again.", exception);
        }
    }

    /**
     * Logs out. A desktop session is only an in-memory object, so discarding it in the UI is enough;
     * this method exists so the service API documents the action from FR11/admin FR07.
     */
    public void logout() {
        // No server-side session store is used in this MVP.
    }
}
