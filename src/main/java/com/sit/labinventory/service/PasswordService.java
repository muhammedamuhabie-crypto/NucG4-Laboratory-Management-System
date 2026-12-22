package com.sit.labinventory.service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Provides secure password hashing and verification for the staff accounts.
 */

public class PasswordService {

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int ITERATIONS = 210000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    private final SecureRandom secureRandom;

    /**
     * Creates a password service with a secure random number generator.
     */
    public PasswordService() {
        this.secureRandom = new SecureRandom();
    }

    /**
     * Creates a salted password hash.
     *
     * @param password password characters
     * @return encoded password hash
     */
    public String hashPassword(char[] password) {
        validatePassword(password);

        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);

        byte[] hash = deriveHash(password, salt, ITERATIONS);

        return ALGORITHM + "$" + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Checks a password against a previously stored hash.
     *
     * @param password password characters to verify
     * @param storedHash previously encoded password hash
     * @return true when the password matches
     */
    public boolean verifyPassword(char[] password, String storedHash) {
        if (password == null || storedHash == null) {
            return false;
        }

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 || !ALGORITHM.equals(parts[0])) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parts[1]);

            if (iterations < 100000 || iterations > 1000000) {
                return false;
            }

            byte[] salt = Base64.getDecoder().decode(parts[2]);
            byte[] expectedHash = Base64.getDecoder().decode(parts[3]);

            if (salt.length != SALT_LENGTH || expectedHash.length != KEY_LENGTH / 8) {
                return false;
            }

            byte[] actualHash = deriveHash(password, salt, iterations);

            return MessageDigest.isEqual(expectedHash, actualHash);

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    /**
     * Derives a password hash using PBKDF2.
     *
     * @param password password characters
     * @param salt random salt
     * @param iterations hashing iteration count
     * @return derived password hash
     */
    private byte[] deriveHash(char[] password, byte[] salt, int iterations) {
        PBEKeySpec specification = new PBEKeySpec(
                password, salt, iterations, KEY_LENGTH
        );

        try {
            SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
            return factory.generateSecret(specification).getEncoded();
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Password security service could not process the password.",
                    exception
            );
        } finally {
            specification.clearPassword();
        }
    }

    /**
     * Checks the password requirements.
     *
     * @param password password to validate
     */
    private void validatePassword(char[] password) {
        if (password == null || password.length < 10) {
            throw new IllegalArgumentException(
                    "Password must contain at least 10 characters."
            );
        }
    }
}
