package com.chatop.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldInitializeDatesOnCreation() {

        // Arrange
        User user = new User();
        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        ReflectionTestUtils.invokeMethod(user, "onCreate");

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertEquals(user.getCreatedAt(), user.getUpdatedAt());

        assertFalse(user.getCreatedAt().isBefore(before));
        assertFalse(user.getCreatedAt().isAfter(after));
    }

    @Test
    void shouldUpdateModificationDateWithoutChangingCreationDate() {

        // Arrange
        User user = new User();
        LocalDateTime initialDate = LocalDateTime.of(2026, 1, 1, 12, 0);

        ReflectionTestUtils.setField(user, "createdAt", initialDate);
        ReflectionTestUtils.setField(user, "updatedAt", initialDate);

        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        ReflectionTestUtils.invokeMethod(user, "onUpdate");

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertEquals(initialDate, user.getCreatedAt());
        assertTrue(user.getUpdatedAt().isAfter(initialDate));

        assertFalse(user.getUpdatedAt().isBefore(before));
        assertFalse(user.getUpdatedAt().isAfter(after));
    }
}
