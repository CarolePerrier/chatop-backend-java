package com.chatop.controller;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.oauth2.jwt.Jwt;

import com.chatop.dto.MessageResponse;
import com.chatop.dto.RentalRequest;
import com.chatop.dto.RentalResponse;
import com.chatop.dto.RentalsResponse;
import com.chatop.service.RentalService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RentalControllerTest {

    @Mock
    private RentalService rentalService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private RentalController rentalController;

    private RentalRequest request;
    private RentalResponse rentalResponse;

    @BeforeEach
    void setUp() {

        LocalDateTime date = LocalDateTime.of(
                2026, 12, 13, 12, 0
        );

        request = new RentalRequest(
                "Mas ardéchois",
                BigDecimal.valueOf(180),
                BigDecimal.valueOf(240),
                "Location de vacances en Ardèche"
        );

        rentalResponse = new RentalResponse(
                4,
                "Mas ardéchois",
                BigDecimal.valueOf(180),
                BigDecimal.valueOf(240),
                "http://localhost:8080/uploads/mas-ardechois.jpg",
                "Location de vacances en Ardèche",
                12,
                date,
                date
        );
    }

    @Test
    void shouldRetrieveAllRentals() {

        // Arrange
        RentalsResponse expectedResponse =
                new RentalsResponse(List.of(rentalResponse));

        when(rentalService.getAllRentals())
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<RentalsResponse> response =
                rentalController.getAllRentals();

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(rentalService).getAllRentals();
    }

    @Test
    void shouldRetrieveRentalById() {

        // Arrange
        Integer rentalId = 4;

        when(rentalService.getRentalById(rentalId))
                .thenReturn(rentalResponse);

        // Act
        ResponseEntity<RentalResponse> response =
                rentalController.getRentalById(rentalId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(rentalResponse, response.getBody());

        verify(rentalService).getRentalById(rentalId);
    }

    @Test
    void shouldCreateRental() {

        // Arrange
        Integer userId = 12;

        MockMultipartFile picture = new MockMultipartFile(
                "picture",
                "mas-ardechois.jpg",
                "image/jpeg",
                new byte[]{1, 2, 3}
        );

        MessageResponse expectedResponse =
                new MessageResponse("Rental created !");

        when(jwt.getSubject()).thenReturn("12");

        when(rentalService.createRental(request, picture, userId))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<MessageResponse> response =
                rentalController.createRental(request, picture, jwt);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(rentalService).createRental(request, picture, userId);
    }

    @Test
    void shouldUpdateRental() {

        // Arrange
        Integer rentalId = 4;
        Integer userId = 12;

        MessageResponse expectedResponse =
                new MessageResponse("Rental updated !");

        when(jwt.getSubject()).thenReturn("12");

        when(rentalService.updateRental(rentalId, request, userId))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<MessageResponse> response =
                rentalController.updateRental(rentalId, request, jwt);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(rentalService).updateRental(rentalId, request, userId);
    }
}
