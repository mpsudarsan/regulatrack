package com.regulatrack;

import com.regulatrack.util.Sha256Util;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Sha256Util verifying cryptographic hash correctness, formatting, and repeatability.
 */
public class Sha256UtilTest {

    @Test
    @DisplayName("Calculate SHA-256: Returns 64-character lowercase hex string")
    void testHashFormat() {
        String input = "RegulaTrack Regulatory Report 2026";
        String hash = Sha256Util.calculateHash(input);

        assertNotNull(hash);
        assertEquals(64, hash.length(), "SHA-256 hash must be exactly 64 hexadecimal characters");
        assertTrue(hash.matches("^[a-f0-9]{64}$"), "Hash must contain only lowercase hexadecimal characters");
    }

    @Test
    @DisplayName("Calculate SHA-256: Known test vector (deterministic output)")
    void testDeterministicHash() {
        // Standard test: SHA-256 of empty string is e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855
        String emptyHash = Sha256Util.calculateHash("");
        assertEquals("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", emptyHash);
    }

    @Test
    @DisplayName("Calculate SHA-256: Tampering with single byte changes hash completely (Avalanche effect)")
    void testTamperDetectionAvalancheEffect() {
        String original = "HDR|REGULATRACK|RBI-IN|BATCH-1001|AMT=200000";
        String tampered = "HDR|REGULATRACK|RBI-IN|BATCH-1001|AMT=200001"; // 1 digit changed

        String hash1 = Sha256Util.calculateHash(original);
        String hash2 = Sha256Util.calculateHash(tampered);

        assertNotEquals(hash1, hash2, "Even 1 character modification must produce a completely different SHA-256 hash");
    }

    @Test
    @DisplayName("Calculate SHA-256: Null input throws IllegalArgumentException")
    void testNullInputThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> Sha256Util.calculateHash((String) null));
        assertThrows(IllegalArgumentException.class, () -> Sha256Util.calculateHash((byte[]) null));
    }
}
