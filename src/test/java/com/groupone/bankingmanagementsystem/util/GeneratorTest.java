package com.groupone.bankingmanagementsystem.util;

import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for account-number and transaction-reference generation. */
class GeneratorTest {

    /** Generated account numbers are ten digits without leading zeroes. */
    @Test
    void generatesTenDigitNumbers() {
        for (int index = 0; index < 20; index++) {
            assertTrue(AccountNumberGenerator.generate().matches("^[1-9]\\d{9}$"));
        }
    }

    /** Duplicate candidates are skipped until a free number is found. */
    @Test
    void skipsExistingNumbers() throws Exception {
        AtomicInteger calls = new AtomicInteger();
        String result = AccountNumberGenerator.generateUnique(candidate -> calls.incrementAndGet() < 3);
        assertEquals(3, calls.get());
        assertTrue(result.matches("^[1-9]\\d{9}$"));
    }

    /** Transaction and transfer references follow the documented pattern. */
    @Test
    void generatesReadableReferences() {
        assertTrue(ReferenceGenerator.transactionReference().matches("^TXN-\\d{8}-\\d{6}$"));
        assertTrue(ReferenceGenerator.transferReference().matches("^TRF-\\d{8}-\\d{6}$"));
    }
}
