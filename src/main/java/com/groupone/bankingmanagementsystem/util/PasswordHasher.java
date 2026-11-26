package com.groupone.bankingmanagementsystem.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Creates and verifies salted PBKDF2 password/PIN hashes.
 *
 * <p>The application never stores a plain-text PIN or admin password. A stored hash looks like:
 * {@code $PBKDF2-HMAC-SHA256$120000$<base64-salt>$<base64-hash>}. The iteration count is stored
 * with the hash so it can be increased later without breaking existing records.</p>
 *
 * <p>This uses only the JDK, so no extra security dependency is required for the course project.</p>
 */
public final class PasswordHasher {

    /** Name of the JDK secret-key algorithm used for hashing. */
    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";

    /** Number of PBKDF2 rounds. More rounds make guessing slower. */
    private static final int ITERATIONS = 120_000;

    /** Number of random salt bytes added to every password before hashing. */
    private static final int SALT_BYTES = 16;

    /** Length of the derived key in bits. */
    private static final int KEY_BITS = 256;

    /** Prefix stored in the database so we know which algorithm produced the hash. */
    private static final String FORMAT_PREFIX = "PBKDF2-HMAC-SHA256";

    /** Secure random generator for salts. */
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Utility class: no instances are needed. */
    private PasswordHasher() {
    }

    /**
     * Hashes a plain-text password or PIN with a new random salt.
     *
     * @param plainText the password/PIN supplied by the user; must not be {@code null}
     * @return the encoded hash to store in the database
     * @throws IllegalArgumentException if {@code plainText} is {@code null}
     */
    public static String hash(String plainText) {
        if (plainText == null) {
            throw new IllegalArgumentException("Password/PIN cannot be null.");
        }

        byte[] salt = new byte[SALT_BYTES];
        RANDOM.nextBytes(salt);

        final byte[] derived;
        try {
            derived = derive(plainText.toCharArray(), salt, ITERATIONS);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException exception) {
            // PBKDF2WithHmacSHA256 is required by the JDK, so this indicates a broken JVM.
            throw new IllegalStateException("PBKDF2 hashing is unavailable on this JVM.", exception);
        }

        // Base64 turns raw bytes into text that can safely be stored in VARCHAR columns.
        Base64.Encoder encoder = Base64.getEncoder();
        return "$" + FORMAT_PREFIX
                + "$" + ITERATIONS
                + "$" + encoder.encodeToString(salt)
                + "$" + encoder.encodeToString(derived);
    }

    /**
     * Checks a supplied password/PIN against a stored hash.
     *
     * <p>A malformed stored hash is treated as a failed check rather than an exception, so a bad
     * database value cannot crash the login screen.</p>
     *
     * @param plainText the password/PIN supplied by the user
     * @param storedHash the encoded hash read from the database
     * @return {@code true} only when the credentials match
     */
    public static boolean verify(String plainText, String storedHash) {
        if (plainText == null || storedHash == null) {
            return false;
        }

        try {
            String[] parts = storedHash.split("\\$");
            // parts[0] is empty because the encoded hash starts with '$'.
            if (parts.length != 5 || !FORMAT_PREFIX.equals(parts[1])) {
                return false;
            }

            int iterations = Integer.parseInt(parts[2]);
            byte[] salt = Base64.getDecoder().decode(parts[3]);
            byte[] expected = Base64.getDecoder().decode(parts[4]);
            byte[] actual = derive(plainText.toCharArray(), salt, iterations);

            // isEqual compares in constant time, which avoids leaking match position.
            return MessageDigest.isEqual(expected, actual);
        } catch (IllegalArgumentException | NoSuchAlgorithmException | InvalidKeySpecException exception) {
            return false;
        }
    }

    /**
     * Runs PBKDF2 and returns the raw derived key bytes.
     *
     * @param characters password characters
     * @param salt random salt
     * @param iterations iteration count stored with the hash
     * @return derived key bytes
     * @throws NoSuchAlgorithmException if the JDK does not support PBKDF2
     * @throws InvalidKeySpecException if the key specification is invalid
     */
    private static byte[] derive(char[] characters, byte[] salt, int iterations)
            throws NoSuchAlgorithmException, InvalidKeySpecException {
        PBEKeySpec specification = new PBEKeySpec(characters, salt, iterations, KEY_BITS);
        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(specification).getEncoded();
        } finally {
            // Clear password characters from memory as soon as possible.
            specification.clearPassword();
        }
    }
}
