package com.groupone.bankingmanagementsystem.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests for salted PBKDF2 PIN/password hashing. */
class PasswordHasherTest {

    /** A newly generated hash verifies against the original PIN. */
    @Test
    void verifiesCorrectPin() {
        String hash = PasswordHasher.hash("1234");
        assertTrue(PasswordHasher.verify("1234", hash));
    }

    /** A wrong PIN does not verify. */
    @Test
    void rejectsWrongPin() {
        String hash = PasswordHasher.hash("1234");
        assertFalse(PasswordHasher.verify("4321", hash));
    }

    /** Two hashes of the same PIN differ because each has a random salt. */
    @Test
    void usesUniqueSalts() {
        String first = PasswordHasher.hash("1234");
        String second = PasswordHasher.hash("1234");
        org.junit.jupiter.api.Assertions.assertNotEquals(first, second);
    }

    /** Malformed stored hashes fail safely instead of throwing. */
    @Test
    void rejectsMalformedHash() {
        assertFalse(PasswordHasher.verify("1234", "not-a-hash"));
        assertFalse(PasswordHasher.verify("1234", null));
    }
}
