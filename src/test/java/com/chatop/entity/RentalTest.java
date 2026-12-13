package com.chatop.entity;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class RentalTest {

    @Test
    void shouldInitializeDatesOnCreation() {

        // Arrange
        Rental rental = new Rental();
        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        rental.prePersist();

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertNotNull(rental.getCreatedAt());
        assertNotNull(rental.getUpdatedAt());
        assertEquals(rental.getCreatedAt(), rental.getUpdatedAt());

        assertFalse(rental.getCreatedAt().isBefore(before));
        assertFalse(rental.getCreatedAt().isAfter(after));
    }

    @Test
    void shouldUpdateModificationDateWithoutChangingCreationDate() {

        // Arrange
        Rental rental = new Rental();
        LocalDateTime initialDate = LocalDateTime.of(2026, 1, 1, 12, 0);

        ReflectionTestUtils.setField(rental, "createdAt", initialDate);
        ReflectionTestUtils.setField(rental, "updatedAt", initialDate);

        LocalDateTime before = LocalDateTime.now(ZoneOffset.UTC);

        // Act
        rental.preUpdate();

        // Assert
        LocalDateTime after = LocalDateTime.now(ZoneOffset.UTC);

        assertEquals(initialDate, rental.getCreatedAt());
        assertTrue(rental.getUpdatedAt().isAfter(initialDate));

        assertFalse(rental.getUpdatedAt().isBefore(before));
        assertFalse(rental.getUpdatedAt().isAfter(after));
    }
}
