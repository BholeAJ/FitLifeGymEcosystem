package com.fitlife.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

/**
 * Salted one-way hashing for user passwords.
 *
 * <p>The stored value is {@code SHA-256( salt || password )} rendered as a
 * lowercase hexadecimal string. The salt is generated per account and stored
 * alongside the hash in {@code user_account.salt}, so two users with the same
 * password never share a hash.</p>
 *
 * <p>This class is a utility holder: it is {@code final} and cannot be
 * instantiated.</p>
 *
 * @author INFO5100 Final Project
 */
public final class PasswordUtil {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int SALT_BYTES = 16;

    private PasswordUtil() {
        // utility class - no instances
    }

    /**
     * @return a fresh 32-character hexadecimal salt
     */
    public static String generateSalt() {
        byte[] bytes = new byte[SALT_BYTES];
        RANDOM.nextBytes(bytes);
        return toHex(bytes);
    }

    /**
     * Hashes a plain-text password with the supplied salt.
     *
     * @param salt     the per-account salt
     * @param password the plain-text password
     * @return the hexadecimal SHA-256 digest
     */
    public static String hash(String salt, String password) {
        if (salt == null) {
            salt = "";
        }
        if (password == null) {
            password = "";
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] out = digest.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return toHex(out);
        } catch (NoSuchAlgorithmException ex) {
            // SHA-256 is mandated by the Java platform; this cannot happen.
            throw new IllegalStateException("SHA-256 algorithm is unavailable", ex);
        }
    }

    /**
     * Constant-time comparison of a candidate password against a stored hash.
     *
     * @param salt      the salt stored with the account
     * @param candidate the password typed by the user
     * @param storedHash the hash stored with the account
     * @return {@code true} when the candidate password matches
     */
    public static boolean verify(String salt, String candidate, String storedHash) {
        if (storedHash == null) {
            return false;
        }
        String computed = hash(salt, candidate);
        return MessageDigest.isEqual(
                computed.getBytes(StandardCharsets.UTF_8),
                storedHash.getBytes(StandardCharsets.UTF_8));
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }
}
