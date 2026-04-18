package com.expensetracker.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Simple password hashing using SHA-256 + salt.
 *
 * Production note: replace with BCrypt (e.g. jBCrypt library) for stronger security.
 * Format stored: BASE64(salt) + "$" + BASE64(sha256(salt + password))
 */
public class PasswordUtil {

    private static final String ALGORITHM  = "SHA-256";
    private static final int    SALT_BYTES = 16;

    private PasswordUtil() {}

    /** Hash a plain-text password and return the storable string. */
    public static String hash(String plainText) {
        byte[] salt = generateSalt();
        byte[] hash = sha256(salt, plainText);
        return Base64.getEncoder().encodeToString(salt) + "$" +
               Base64.getEncoder().encodeToString(hash);
    }

    /** Verify a plain-text password against a stored hash string. */
    public static boolean verify(String plainText, String storedHash) {
        try {
            String[] parts = storedHash.split("\\$");
            if (parts.length != 2) return false;
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            byte[] actual   = sha256(salt, plainText);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        new SecureRandom().nextBytes(salt);
        return salt;
    }

    private static byte[] sha256(byte[] salt, String plainText) {
        try {
            MessageDigest md = MessageDigest.getInstance(ALGORITHM);
            md.update(salt);
            md.update(plainText.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
