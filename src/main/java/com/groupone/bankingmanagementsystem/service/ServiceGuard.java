package com.groupone.bankingmanagementsystem.service;

import com.groupone.bankingmanagementsystem.model.Account;
import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.exception.AuthenticationException;
import com.groupone.bankingmanagementsystem.service.exception.ValidationException;

/** Shared permission and account-state checks used by service methods (NFR-02). */
public final class ServiceGuard {

    /** Utility class: no instances are needed. */
    private ServiceGuard() {
    }

    /**
     * Ensures a customer is accessing only their own account.
     *
     * @param session active customer session
     * @param accountNumber requested account number
     * @throws AuthenticationException when there is no session
     * @throws ValidationException when the number belongs to someone else
     */
    public static void requireOwnAccount(CustomerSession session, String accountNumber)
            throws AuthenticationException, ValidationException {
        if (session == null) {
            throw new AuthenticationException("Please log in first.");
        }
        if (!session.owns(accountNumber)) {
            throw new ValidationException("You can access only your own account.");
        }
    }

    /**
     * Ensures an admin operation has an authenticated administrator.
     *
     * @param session active admin session
     * @throws AuthenticationException when there is no session
     */
    public static void requireAdmin(AdminSession session) throws AuthenticationException {
        if (session == null) {
            throw new AuthenticationException("Administrator login is required.");
        }
    }

    /**
     * Ensures the account is enabled before a financial operation.
     *
     * @param account account to check
     * @throws ValidationException when the account is disabled
     */
    public static void requireActive(Account account) throws ValidationException {
        if (account == null || !account.isActive()) {
            throw new ValidationException("Account is disabled. Contact an administrator.");
        }
    }
}
