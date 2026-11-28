package com.chatop;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class PasswordEncoderTest {

    @Test
    void testPasswordHashing() {

        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        String password = "MotDePasseTest123!";
        String hashedPassword = encoder.encode(password);

        assertNotEquals(password, hashedPassword);
        assertTrue(encoder.matches(password, hashedPassword));
        assertFalse(encoder.matches("MauvaisMotDePasse", hashedPassword));
    }
}
