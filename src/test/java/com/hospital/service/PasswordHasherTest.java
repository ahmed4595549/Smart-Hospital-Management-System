package com.hospital.service;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHasherTest {
    @Test
    void correctAndWrongPassword() {
        PasswordHasher hasher = new PasswordHasher();
        String hash = hasher.hash("TestPassword123");
        assertTrue(new PasswordHasher().verify("TestPassword123", hash));
        assertFalse(hasher.verify("wrong", hash));
    }

    @Test
    void differentSalts() {
        PasswordHasher hasher = new PasswordHasher();
        assertNotEquals(hasher.hash("same"), hasher.hash("same"));
    }

    @Test
    void invalidInput() {
        PasswordHasher hasher = new PasswordHasher();
        assertThrows(IllegalArgumentException.class, () -> hasher.hash(""));
        assertFalse(hasher.verify("password", "invalid"));
        assertFalse(hasher.verify(null, null));
    }
}
