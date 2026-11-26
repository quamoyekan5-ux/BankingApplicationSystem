package com.groupone.bankingmanagementsystem.util;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests for the input rules listed in the PRD. */
class InputValidatorTest {

    /** Valid phone numbers are normalised to digits. */
    @Test
    void acceptsFormattedPhone() {
        assertEquals("08012345678", InputValidator.requirePhone("0801 234 5678"));
    }

    /** Short phone numbers are rejected. */
    @Test
    void rejectsShortPhone() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePhone("123"));
    }

    /** Reasonable e-mail addresses are accepted and lower-cased. */
    @Test
    void acceptsEmail() {
        assertEquals("student@example.com", InputValidator.requireEmail(" Student@Example.com "));
    }

    /** Malformed e-mail addresses are rejected. */
    @Test
    void rejectsEmailWithoutDot() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requireEmail("student@example"));
    }

    /** A PIN must be exactly four digits. */
    @Test
    void validatesPinLength() {
        assertEquals("1234", InputValidator.requirePin("1234"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePin("123"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePin("12ab"));
    }

    /** Money text with the Naira symbol and commas is parsed with BigDecimal. */
    @Test
    void parsesFormattedAmount() {
        BigDecimal amount = InputValidator.requirePositiveAmount("₦50,000.50");
        assertEquals(new BigDecimal("50000.50"), amount);
    }

    /** Zero, negative and overly precise amounts are rejected. */
    @Test
    void rejectsBadAmounts() {
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePositiveAmount("0"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePositiveAmount("-10"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePositiveAmount("10.123"));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requirePositiveAmount("abc"));
    }

    /** Account numbers must have ten digits. */
    @Test
    void validatesAccountNumber() {
        assertEquals("1023456789", InputValidator.requireAccountNumber(" 1023456789 "));
        assertThrows(IllegalArgumentException.class, () -> InputValidator.requireAccountNumber("123"));
    }

    /** Blank optional dates become null; ISO dates parse correctly. */
    @Test
    void parsesOptionalDate() {
        assertNull(InputValidator.optionalDate(""));
        assertEquals("2003-07-10", InputValidator.optionalDate("2003-07-10").toString());
        assertThrows(IllegalArgumentException.class, () -> InputValidator.optionalDate("10/07/2003"));
    }
}
