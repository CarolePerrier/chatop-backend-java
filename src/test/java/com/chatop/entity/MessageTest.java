package com.chatop.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class MessageTest {

    @Test
    void shouldInitializeDatesOnCreation() {

        // Arrange
        Message message = new Message();
        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        message.prePersist();

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertNotNull(message.getCreatedAt());
        assertNotNull(message.getUpdatedAt());
        assertEquals(message.getCreatedAt(), message.getUpdatedAt());

        assertFalse(message.getCreatedAt().isBefore(before));
        assertFalse(message.getCreatedAt().isAfter(after));
    }

    @Test
    void shouldUpdateModificationDateWithoutChangingCreationDate() {

        // Arrange
        Message message = new Message();
        LocalDateTime initialDate = LocalDateTime.of(2026, 1, 1, 12, 0);

        ReflectionTestUtils.setField(message, "createdAt", initialDate);
        ReflectionTestUtils.setField(message, "updatedAt", initialDate);

        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        message.preUpdate();

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertEquals(initialDate, message.getCreatedAt());
        assertTrue(message.getUpdatedAt().isAfter(initialDate));

        assertFalse(message.getUpdatedAt().isBefore(before));
        assertFalse(message.getUpdatedAt().isAfter(after));
    }
}
