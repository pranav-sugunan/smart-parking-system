package com.parking.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Utility class for password hashing and verification.
 *
 * Currently uses SHA-256. For enhanced security in a future phase,
 * consider migrating to bcrypt or Argon2 (which include salting and
 * work factors to resist brute-force attacks).
 *
 * This is a utility class and cannot be instantiated.
 */
public final class PasswordUtil {

    private static final Logger LOGGER = Logger.getLogger(PasswordUtil.class.getName());
    private static final String ALGORITHM = "SHA-256";

    private PasswordUtil() {
        // Prevent instantiation
    }

    /**
     * Hashes a plain-text password using SHA-256.
     *
     * @param plainPassword the raw input password
     * @return the lowercase hexadecimal SHA-256 hash
     * @throws RuntimeException if the hashing algorithm is unavailable (should never happen on Java 8+)
     */
    public static String hash(String plainPassword) {
        try {
            MessageDigest digest = MessageDigest.getInstance(ALGORITHM);
            byte[] hashBytes = digest.digest(plainPassword.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            LOGGER.log(Level.SEVERE, "SHA-256 algorithm unavailable — this should never happen.", e);
            throw new RuntimeException("Password hashing failed.", e);
        }
    }

    /**
     * Verifies a plain-text password against a stored hash.
     *
     * @param plainPassword  the raw input from the user
     * @param hashedPassword the stored hash to compare against
     * @return {@code true} if the password produces the same hash, {@code false} otherwise
     */
    public static boolean verify(String plainPassword, String hashedPassword) {
        return hash(plainPassword).equals(hashedPassword);
    }

    // --- Private helpers ---

    private static String bytesToHex(byte[] bytes) {
        StringBuilder hex = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            hex.append(String.format("%02x", b));
        }
        return hex.toString();
    }
}
