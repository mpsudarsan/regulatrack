package com.regulatrack.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility class for computing SHA-256 cryptographic hashes
 * using java.security.MessageDigest for tamper-evident verification.
 */
public class Sha256Util {

    private Sha256Util() {
    }

    /**
     * Computes the 64-character lowercase hexadecimal SHA-256 hash of a byte array.
     */
    public static String calculateHash(byte[] data) {
        if (data == null) {
            throw new IllegalArgumentException("Data cannot be null for SHA-256 calculation");
        }
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(data);
            StringBuilder hexString = new StringBuilder();
            for (byte b : hashBytes) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available in Java runtime", e);
        }
    }

    /**
     * Computes the SHA-256 hash of a String.
     */
    public static String calculateHash(String input) {
        if (input == null) {
            throw new IllegalArgumentException("Input string cannot be null");
        }
        return calculateHash(input.getBytes(StandardCharsets.UTF_8));
    }
}
