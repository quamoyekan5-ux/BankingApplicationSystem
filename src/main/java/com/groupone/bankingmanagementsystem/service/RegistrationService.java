package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.CredentialDao;
import com.groupone.bankingmanagementsystem.dao.CustomerDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCredentialDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCustomerDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.model.AccountType;
import com.groupone.bankingmanagementsystem.model.Customer;
import com.groupone.bankingmanagementsystem.service.dto.RegistrationRequest;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.service.exception.ValidationException;
import com.groupone.bankingmanagementsystem.util.AccountFactory;
import com.groupone.bankingmanagementsystem.util.AccountNumberGenerator;
import com.groupone.bankingmanagementsystem.util.DBConnection;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import com.groupone.bankingmanagementsystem.util.PasswordHasher;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

/** Implements customer registration and system-generated account numbers (FR01-FR02). */
public final class RegistrationService {

    private final CustomerDao customerDao;
    private final AccountDao accountDao;
    private final CredentialDao credentialDao;

    /** Creates the service with the default JDBC DAOs. */
    public RegistrationService() {
        this(new JdbcCustomerDao(), new JdbcAccountDao(), new JdbcCredentialDao());
    }

    /**
     * Creates the service with injected DAOs for testing.
     *
     * @param customerDao customer data access
     * @param accountDao account data access
     * @param credentialDao credential data access
     */
    public RegistrationService(CustomerDao customerDao, AccountDao accountDao, CredentialDao credentialDao) {
        this.customerDao = customerDao;
        this.accountDao = accountDao;
        this.credentialDao = credentialDao;
    }

    /**
     * Validates a registration form and saves the customer, account and hashed PIN together.
     *
     * <p>The three inserts share one JDBC transaction. If any insert fails, none of the records
     * remain in the database.</p>
     *
     * @param request form data from the registration screen
     * @return the generated 10-digit account number
     * @throws BankingException when validation or database work fails
     */
    public String register(RegistrationRequest request) throws BankingException {
        if (request == null) {
            throw new ValidationException("Registration details are required.");
        }

        final String firstName;
        final String lastName;
        final String phone;
        final String email;
        final String address;
        final String gender;
        final String occupation;
        final String pin;
        final AccountType type;
        try {
            firstName = InputValidator.requireName(request.getFirstName(), "First name");
            lastName = InputValidator.requireName(request.getLastName(), "Last name");
            phone = InputValidator.requirePhone(request.getPhone());
            email = InputValidator.requireEmail(request.getEmail());
            address = InputValidator.requireText(request.getAddress(), "Address", 255);
            gender = InputValidator.optionalText(request.getGender(), "Gender", 20);
            occupation = InputValidator.optionalText(request.getOccupation(), "Occupation", 100);
            pin = InputValidator.requirePin(request.getPin());
            InputValidator.requirePin(request.getConfirmPin());
            InputValidator.requireMatchingPins(pin, request.getConfirmPin());
            type = request.getAccountType();
            if (type == null) {
                throw new ValidationException("Select an account type.");
            }
            // Date is validated by the UI before the request is created, but we validate again here.
            if (request.getDateOfBirth() != null && request.getDateOfBirth().isAfter(java.time.LocalDate.now())) {
                throw new ValidationException("Date of birth cannot be in the future.");
            }
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        try {
            if (customerDao.findByEmail(email).isPresent()) {
                throw new ValidationException("That email is already registered.");
            }
            if (customerDao.findByPhone(phone).isPresent()) {
                throw new ValidationException("That phone number is already registered.");
            }

            String accountNumber = AccountNumberGenerator.generateUnique(accountDao::exists);
            LocalDateTime now = LocalDateTime.now();
            Customer customer = new Customer(0, firstName, lastName, phone, email, address,
                    request.getDateOfBirth(), gender, occupation, now);
            String pinHash = PasswordHasher.hash(pin);

            try (Connection connection = DBConnection.getConnection()) {
                connection.setAutoCommit(false);
                try {
                    long customerId = customerDao.insert(connection, customer);
                    Account account = AccountFactory.create(type, 0, accountNumber, customerId,
                            BigDecimal.ZERO, AccountStatus.ACTIVE, now);
                    accountDao.insert(connection, account);
                    credentialDao.insertCustomerHash(connection, customerId, pinHash);
                    connection.commit();
                    return accountNumber;
                } catch (SQLException exception) {
                    TransactionSupport.rollbackQuietly(connection, exception);
                    throw new BankingException("Unable to create the account. Please try again.", exception);
                }
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to check registration details. Please try again.", exception);
        }
    }
}
