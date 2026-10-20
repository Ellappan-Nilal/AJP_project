package com.daily_diary;

import com.daily_diary.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    @Test
    @DisplayName("Should reject empty user name")
    void shouldRejectEmptyName() {
        UserService service = new UserService();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.registerUser("   ", "user@example.com", "secret123"));
        assertTrue(ex.getMessage().toLowerCase().contains("name"));
    }

    @Test
    @DisplayName("Should reject invalid email")
    void shouldRejectInvalidEmail() {
        UserService service = new UserService();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> service.registerUser("Alice", "bad-email", "secret123"));
        assertTrue(ex.getMessage().contains("email"));
    }

    @Test
    @DisplayName("Should hash password and keep it secure")
    void shouldHashPassword() {
        UserService service = new UserService();
        String hash = service.hashPassword("secret123");
        assertNotNull(hash);
        assertTrue(hash.startsWith("$2a$") || hash.startsWith("$2y$"));
        assertNotEquals("secret123", hash);
    }
}
