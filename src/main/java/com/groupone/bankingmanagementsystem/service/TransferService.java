package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.dao.AccountDao;
import com.groupone.bankingmanagementsystem.dao.CredentialDao;
import com.groupone.bankingmanagementsystem.dao.TransferDao;
import com.groupone.bankingmanagementsystem.dao.TransactionDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcAccountDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcCredentialDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcTransferDao;
import com.groupone.bankingmanagementsystem.dao.jdbc.JdbcTransactionDao;
import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.model.TransactionStatus;
import com.groupone.bankingmanagementsystem.model.TransactionType;
import com.groupone.bankingmanagementsystem.model.Transfer;
import com.groupone.bankingmanagementsystem.service.dto.TransferResult;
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

/** Processes atomic transfers between two accounts in this application (FR07/NFR-03). */
public final class TransferService {

    private final AccountDao accountDao;
    private final CredentialDao credentialDao;
    private final TransactionDao transactionDao;
    private final TransferDao transferDao;

    /** Creates the service with the default JDBC DAOs. */
    public TransferService() {
        this(new JdbcAccountDao(), new JdbcCredentialDao(), new JdbcTransactionDao(), new JdbcTransferDao());
    }

    /**
     * Creates the service with injected DAOs for testing.
     *
     * @param accountDao account data access
     * @param credentialDao credential data access
     * @param transactionDao ledger data access
     * @param transferDao transfer header data access
     */
    public TransferService(AccountDao accountDao, CredentialDao credentialDao,
                           TransactionDao transactionDao, TransferDao transferDao) {
        this.accountDao = accountDao;
        this.credentialDao = credentialDao;
        this.transactionDao = transactionDao;
        this.transferDao = transferDao;
    }

    /**
     * Debits the sender, credits an active recipient and writes both ledger entries atomically.
     *
     * <p>Both account rows are locked with {@code SELECT ... FOR UPDATE} in account-number order.
     * This prevents a concurrent transfer from changing a balance midway and reduces the chance of
     * deadlocks between opposite transfers.</p>
     *
     * @param session active sender session
     * @param recipientNumber recipient account number
     * @param amountText amount to send
     * @param pin sender PIN confirmation
     * @return references and committed sender balance
     * @throws BankingException on validation, security or database failure
     */
    public TransferResult transfer(CustomerSession session, String recipientNumber,
                                   String amountText, String pin) throws BankingException {
        if (session == null) {
            throw new AuthenticationException("Please log in first.");
        }

        final String senderNumber = session.getAccountNumber();
        final String recipient;
        final BigDecimal amount;
        final String enteredPin;
        try {
            recipient = InputValidator.requireAccountNumber(recipientNumber);
            amount = InputValidator.requirePositiveAmount(amountText);
            enteredPin = InputValidator.requirePin(pin);
            if (senderNumber.equals(recipient)) {
                throw new ValidationException("You cannot transfer to your own account.");
            }
        } catch (IllegalArgumentException exception) {
            throw new ValidationException(exception.getMessage());
        }

        verifyPinForUser(session, enteredPin);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                // Lock rows in a stable order so two opposite transfers cannot deadlock.
                String firstNumber = senderNumber.compareTo(recipient) < 0 ? senderNumber : recipient;
                String secondNumber = firstNumber.equals(senderNumber) ? recipient : senderNumber;

                Account first = accountDao.findForUpdate(connection, firstNumber)
                        .orElseThrow(() -> new NotFoundException("Account not found."));
                Account second = accountDao.findForUpdate(connection, secondNumber)
                        .orElseThrow(() -> new NotFoundException("Recipient account does not exist."));

                Account sender = first.getAccountNumber().equals(senderNumber) ? first : second;
                Account receiver = first.getAccountNumber().equals(recipient) ? first : second;

                ServiceGuard.requireOwnAccount(session, sender.getAccountNumber());
                ServiceGuard.requireActive(sender);
                ServiceGuard.requireActive(receiver);

                if (!sender.hasSufficientFunds(amount)) {
                    throw new InsufficientFundsException();
                }
                if (!accountDao.debitIfSufficient(connection, sender.getAccountId(), amount)) {
                    throw new InsufficientFundsException();
                }
                if (!accountDao.credit(connection, receiver.getAccountId(), amount)) {
                    throw new BankingException("The recipient could not be credited. Please try again.");
                }

                BigDecimal senderBalanceAfter = sender.getBalance().subtract(amount);
                BigDecimal receiverBalanceAfter = receiver.getBalance().add(amount);
                LocalDateTime now = LocalDateTime.now();

                String transferReference = ReferenceGenerator.transferReference();
                String debitReference = ReferenceGenerator.transactionReference();
                String creditReference = ReferenceGenerator.transactionReference();
                while (creditReference.equals(debitReference)) {
                    creditReference = ReferenceGenerator.transactionReference();
                }

                transactionDao.insert(connection, new Transaction(0, debitReference, sender.getAccountId(),
                        TransactionType.TRANSFER_OUT, amount, senderBalanceAfter,
                        TransactionStatus.COMPLETED, recipient,
                        "Transfer to " + recipient, now));
                transactionDao.insert(connection, new Transaction(0, creditReference, receiver.getAccountId(),
                        TransactionType.TRANSFER_IN, amount, receiverBalanceAfter,
                        TransactionStatus.COMPLETED, senderNumber,
                        "Transfer from " + senderNumber, now));
                transferDao.insert(connection, new Transfer(0, transferReference, sender.getAccountId(),
                        receiver.getAccountId(), amount, TransactionStatus.COMPLETED, now));

                connection.commit();
                return new TransferResult(transferReference, debitReference, creditReference,
                        senderNumber, recipient, amount, senderBalanceAfter);
            } catch (BankingException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw exception;
            } catch (SQLException exception) {
                TransactionSupport.rollbackQuietly(connection, exception);
                throw new BankingException("Unable to complete the transfer. Please try again.", exception);
            }
        } catch (SQLException exception) {
            throw new BankingException("Unable to start the transfer. Please try again.", exception);
        }
    }

    /**
     * Verifies a PIN and converts database failures into user-safe service errors.
     *
     * @param session active session
     * @param pin entered PIN
     */
    private void verifyPinForUser(CustomerSession session, String pin) throws BankingException {
        try {
            verifyPin(session, pin);
        } catch (SQLException exception) {
            throw new BankingException("Unable to verify PIN. Please try again.", exception);
        }
    }

    /**
     * Verifies that the PIN belongs to the logged-in customer.
     *
     * @param session active session
     * @param pin entered PIN
     */
    private void verifyPin(CustomerSession session, String pin) throws BankingException, SQLException {
        String storedHash = credentialDao.findHashByCustomerId(session.getCustomer().getId())
                .orElseThrow(() -> new AuthenticationException("PIN could not be verified."));
        if (!PasswordHasher.verify(pin, storedHash)) {
            throw new AuthenticationException("Incorrect PIN.");
        }
    }
}
