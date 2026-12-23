package com.edms;

import com.edms.utils.PasswordUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PasswordUtilsTest {

    @Test
    void hashAndVerifyValidPassword() {
        String hash = PasswordUtils.hash("123456");
        assertTrue(hash.contains(":"));
        assertTrue(PasswordUtils.verify("123456", hash));
        assertFalse(PasswordUtils.verify("654321", hash));
    }

    @Test
    void differentSaltsProduceDifferentHashes() {
        String h1 = PasswordUtils.hash("abc123");
        String h2 = PasswordUtils.hash("abc123");
        assertNotEquals(h1, h2);
        assertTrue(PasswordUtils.verify("abc123", h1));
        assertTrue(PasswordUtils.verify("abc123", h2));
    }
}
