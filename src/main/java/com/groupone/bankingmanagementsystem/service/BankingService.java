package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.CredentialDao;
import com.groupone.bankingmanagementsystem.dao.CustomerDao;
import com.groupone.bankingmanagementsystem.dao.TransactionDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCredentialDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCustomerDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcTransactionDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.Customer;
import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.model.TransactionStatus;
import com.groupone.bankingmanagementsystem.model.TransactionType;
import com.groupone.bankingmanagementsystem.service.dto.DashboardData;
import com.groupone.bankingmanagementsystem.service.dto.Receipt;
import com.groupone.bankingmanagementsystem.service.exception.AuthenticationException;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.service.exception.InsufficientFundsException;
import com.groupone.bankingmanagementsystem.service.exception.NotFoundException;
import com.groupone.bankingmanagementsystem.service.exception.ValidationException;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import com.groupone.bankingmanagementsystem.util.PasswordHasher;
import com.groupone.bankingmanagementsystem.util.ReferenceGenerator;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Customer-facing banking operations: dashboard, deposit, withdrawal, PIN and profile changes. */
public final class BankingService {

    private final AccountDao accountDao;
    private final CustomerDao customerDao;
    private final CredentialDao credentialDao;
    private final TransactionDao transactionDao;

    /** Creates the service with the default JDBC DAOs. */
    public BankingService() {
        this(new JdbcAccountDao(), new JdbcCustomerDao(), new JdbcCredentialDao(), new JdbcTransactionDao());
    }

    /**
     * Creates the service with injected DAOs for testing.
     *
     * @param accountDao account data access
     * @param customerDao customer data access
     * @param credentialDao credential data access
     * @param transactionDao ledger data access
     */
    public BankingService(AccountDao accountDao, CustomerDao customerDao,
                          CredentialDao credentialDao, TransactionDao transactionDao) {
        this.accountDao = accountDao;
        this.customerDao = customerDao;
        this.credentialDao = credentialDao;
        this.transactionDao = transactionDao;
    }

    /**
     * Loads fresh dashboard data from the database.
     *
     * @param session active customer session
     * @return customer and current account state
     * @throws BankingException on permission or database failure
     */
    public DashboardData getDashboard(CustomerSession session) throws BankingException {
        requireSession(session);
        try {
            Account account = reloadOwnAccount(session);
            Customer customer = customerDao.findById(account.getCustomerId())
                    .orElseThrow(() -> new NotFoundException("Customer details could not be loaded."));
            return new DashboardData(customer, account);
        } catch (SQLException exception) {
            throw new BankingException("Unable to load the dashboard. Please try again.", exception);
        }
    }

    /**
     * Deposits money and records a ledger entry in one database transaction.
     *
     * @param session active customer session
     * @param amountText amount entered in the UI
     * @param description optional note for the ledger
     * @return receipt with the committed balance
     * @throws BankingException on validation or database failure
     */
    public Receipt deposit(CustomerSession session, String amountText, String description)
            throws BankingException {
        requireSession(session);
        BigDecimal amount = parseAmount(amountText);
        String accountNumber = session.getAccountNumber();

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account = lockOwnAccount(connection, session, accountNumber);
                ServiceGuard.requireActive(account);

                BigDecimal newBalance = account.getBalance().add(amount);
                if (!accountDao.updateBalance(connection, account.getAccountId(), newBalance)) {
                    throw new BankingException("Unable to update the balance. Please try again.");
                }

                LocalDateTime now = LocalDateTime.now();
                Transaction entry = new Transaction(0, ReferenceGenerator.transactionReference(),
                        account.getAccountId(), TransactionType.DEPOSIT, amount, newBalance,
                        TransactionStatus.COMPLETED, null,
                        description == null || description.isBlank() ? "Simulated deposit" : description, now);
                transactionDao.insert(connection, entry);

                connection.commit();
                return new Receipt(entry.getReference(), "Deposit successful", accountNumber,
                        amount, newBalance, now);
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to complete the deposit. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the deposit. Please try again.", exception);
        }
    }

    /**
     * Withdraws money after checking the PIN, enabled status and available balance.
     *
     * @param session active customer session
     * @param amountText amount entered in the UI
     * @param pin 4-digit PIN
     * @return receipt with the committed balance
     * @throws BankingException on validation, security or database failure
     */
    public Receipt withdraw(CustomerSession session, String amountText, String pin) throws BankingException {
        requireSession(session);
        BigDecimal amount = parseAmount(amountText);
        String enteredPin = parsePin(pin);
        verifyPinForUser(session, enteredPin);
        String accountNumber = session.getAccountNumber();

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Account account = lockOwnAccount(connection, session, accountNumber);
                ServiceGuard.requireActive(account);

                if (!account.hasSufficientFunds(amount)) {
                    throw new InsufficientFundsException();
                }
                if (!accountDao.debitIfSufficient(connection, account.getAccountId(), amount)) {
                    throw new InsufficientFundsException();
                }

                BigDecimal newBalance = account.getBalance().subtract(amount);
                LocalDateTime now = LocalDateTime.now();
                Transaction entry = new Transaction(0, ReferenceGenerator.transactionReference(),
                        account.getAccountId(), TransactionType.WITHDRAWAL, amount, newBalance,
                        TransactionStatus.COMPLETED, null, "Simulated withdrawal", now);
                transactionDao.insert(connection, entry);

                connection.commit();
                return new Receipt(entry.getReference(), "Withdrawal successful", accountNumber,
                        amount, newBalance, now);
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to complete the withdrawal. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the withdrawal. Please try again.", exception);
        }
    }

    /**
     * Changes a customer PIN after verifying the current one.
     *
     * @param session active customer session
     * @param currentPin current PIN
     * @param newPin replacement PIN
     * @param confirmPin confirmation of the replacement PIN
     * @throws BankingException on validation, security or database failure
     */
    public void changePin(CustomerSession session, String currentPin, String newPin, String confirmPin)
            throws BankingException {
        requireSession(session);
        String current = parsePin(currentPin);
        String replacement = parsePin(newPin);
        parsePin(confirmPin);
        try {
            InputValidator.requireMatchingPins(replacement, confirmPin);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }
        verifyPinForUser(session, current);

        String hash = PasswordHasher.hash(replacement);
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!credentialDao.updateCustomerHash(connection, session.getCustomer().getId(), hash)) {
                    throw new BankingException("Unable to change the PIN. Please try again.");
                }
                connection.commit();
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to change the PIN. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the PIN change. Please try again.", exception);
        }
    }

    /**
     * Loads the profile and account details for the profile screen.
     *
     * @param session active customer session
     * @return fresh customer/account data
     * @throws BankingException on permission or database failure
     */
    public DashboardData getProfile(CustomerSession session) throws BankingException {
        return getDashboard(session);
    }

    /**
     * Updates the permitted profile fields, rejecting e-mail/phone values owned by someone else.
     *
     * @param session active customer session
     * @param phone new phone
     * @param email new e-mail
     * @param address new address
     * @param occupation new occupation
     * @throws BankingException on validation or database failure
     */
    public void updateProfile(CustomerSession session, String phone, String email,
                              String address, String occupation) throws BankingException {
        requireSession(session);

        final String validPhone;
        final String validEmail;
        final String validAddress;
        final String validOccupation;
        try {
            validPhone = InputValidator.requirePhone(phone);
            validEmail = InputValidator.requireEmail(email);
            validAddress = InputValidator.requireText(address, "Address", 255);
            validOccupation = InputValidator.optionalText(occupation, "Occupation", 100);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        try {
            customerDao.findByEmail(validEmail).ifPresent(other -> {
                if (other.getId() != session.getCustomer().getId()) {
                    throw new IllegalArgumentException("That email is already registered.");
                }
            });
            customerDao.findByPhone(validPhone).ifPresent(other -> {
                if (other.getId() != session.getCustomer().getId()) {
                    throw new IllegalArgumentException("That phone number is already registered.");
                }
            });
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        } catch (SQLException exception) {
            throw new BankingException("Unable to check profile details. Please try again.", exception);
        }

        Customer customer = session.getCustomer();
        customer.updateProfile(validPhone, validEmail, validAddress, validOccupation);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!customerDao.updateProfile(connection, customer)) {
                    throw new BankingException("Unable to update the profile. Please try again.");
                }
                connection.commit();
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to update the profile. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the profile update. Please try again.", exception);
        }
    }

    /**
     * Locks and reloads the session's own account inside a transaction.
     *
     * @param connection active transaction connection
     * @param session active customer session
     * @param accountNumber expected account number
     * @return locked account
     */
    private Account lockOwnAccount(Connection connection, CustomerSession session, String accountNumber)
            throws BankingException, SQLException {
        ServiceGuard.requireOwnAccount(session, accountNumber);
        return accountDao.findForUpdate(connection, accountNumber)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }

    /**
     * Reloads the session's account with a normal read.
     *
     * @param session active customer session
     * @return current account
     */
    private Account reloadOwnAccount(CustomerSession session) throws BankingException, SQLException {
        String accountNumber = session.getAccountNumber();
        ServiceGuard.requireOwnAccount(session, accountNumber);
        return accountDao.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NotFoundException("Account not found."));
    }

    /**
     * Verifies a PIN and converts database failures into user-safe service errors.
     *
     * @param session active customer session
     * @param pin PIN to check
     */
    private void verifyPinForUser(CustomerSession session, String pin) throws BankingException {
        try {
            verifyPin(session, pin);
        } catch (SQLException exception) {
            throw new BankingException("Unable to verify PIN. Please try again.", exception);
        }
    }

    /**
     * Verifies the current PIN against the stored hash.
     *
     * @param session active customer session
     * @param pin PIN to check
     */
    private void verifyPin(CustomerSession session, String pin) throws BankingException, SQLException {
        String storedHash = credentialDao.findHashByCustomerId(session.getCustomer().getId())
                .orElseThrow(() -> new AuthenticationException("PIN could not be verified."));
        if (!PasswordHasher.verify(pin, storedHash)) {
            throw new AuthenticationException("Incorrect PIN.");
        }
    }

    /**
     * Parses a money amount with friendly validation errors.
     *
     * @param amountText user input
     * @return valid amount
     */
    private BigDecimal parseAmount(String amountText) throws ValidationException {
        try {
            return InputValidator.requirePositiveAmount(amountText);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }
    }

    /**
     * Parses a PIN with friendly validation errors.
     *
     * @param pin user input
     * @return valid PIN
     */
    private String parsePin(String pin) throws ValidationException {
        try {
            return InputValidator.requirePin(pin);
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }
    }

    /**
     * Ensures a session exists before using it.
     *
     * @param session session to check
     */
    private void requireSession(CustomerSession session) throws AuthenticationException {
        if (session == null) {
            throw new AuthenticationException("Please log in first.");
        }
    }
}
