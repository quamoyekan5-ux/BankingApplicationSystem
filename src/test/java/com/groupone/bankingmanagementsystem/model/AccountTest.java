package com.groupone.bankingmanagementsystem.model;

import com.groupone.bankingmanagementsystem.util.AccountFactory;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for encapsulation, inheritance and polymorphism in the account hierarchy. */
class AccountTest {

    /** The factory returns the correct concrete subclass for each product. */
    @Test
    void factoryCreatesConcreteAccounts() {
        Account savings = build(AccountType.SAVINGS);
        Account current = build(AccountType.CURRENT);

        assertTrue(savings instanceof SavingsAccount);
        assertTrue(current instanceof CurrentAccount);
        assertFalse(savings.supportsChequeBook());
        assertTrue(current.supportsChequeBook());
        assertTrue(savings.getProductDescription().contains("Savings"));
        assertTrue(current.getProductDescription().contains("Current"));
    }

    /** Credit and debit methods keep the balance consistent. */
    @Test
    void updatesBalanceThroughControlledMethods() {
        Account account = build(AccountType.SAVINGS);
        account.credit(new BigDecimal("500"));
        assertEquals(new BigDecimal("1500"), account.getBalance());
        account.debit(new BigDecimal("200"));
        assertEquals(new BigDecimal("1300"), account.getBalance());
    }

    /** Debiting more than the balance is rejected. */
    @Test
    void rejectsOverdraw() {
        Account account = build(AccountType.SAVINGS);
        assertThrows(IllegalArgumentException.class,
                () -> account.debit(new BigDecimal("2000")));
    }

    /**
     * Builds a test account.
     *
     * @param type product type
     * @return account with a 1000 starting balance
     */
    private Account build(AccountType type) {
        return AccountFactory.create(type, 1L, "1023456789", 1L,
                new BigDecimal("1000"), AccountStatus.ACTIVE, LocalDateTime.now());
    }
}
