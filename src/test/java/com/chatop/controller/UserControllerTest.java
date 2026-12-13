package com.chatop.controller;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.chatop.dto.UserResponse;
import com.chatop.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    @Test
    void shouldRetrieveUserById() {

        // Arrange
        Integer userId = 12;

        LocalDateTime date = LocalDateTime.of(
                2026, 12, 13, 12, 0
        );

        UserResponse expectedResponse = new UserResponse(
                userId,
                "Utilisateur Test",
                "test@example.com",
                date,
                date
        );

        when(userService.getUserById(userId))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<UserResponse> response =
                userController.getUserById(userId);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(userService).getUserById(userId);
    }
}
