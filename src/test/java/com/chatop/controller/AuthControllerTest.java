package com.chatop.controller;

import java.time.LocalDateTime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import com.chatop.dto.AuthResponse;
import com.chatop.dto.LoginRequest;
import com.chatop.dto.RegisterRequest;
import com.chatop.dto.UserResponse;
import com.chatop.service.AuthService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private AuthService authService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private AuthController authController;

    @Test
    void shouldRegisterUser() {

        // Arrange
        RegisterRequest request = new RegisterRequest(
                "Test User",
                "test@example.com",
                "MotDePasseTest123!"
        );

        AuthResponse expectedResponse = new AuthResponse("test-token");

        when(authService.register(request)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<AuthResponse> response = authController.register(request);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(authService).register(request);
    }

    @Test
    void shouldLoginUser() {

        // Arrange
        LoginRequest request = new LoginRequest(
                "test@example.com",
                "MotDePasseTest123!"
        );

        AuthResponse expectedResponse = new AuthResponse("test-token");

        when(authService.login(request)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<AuthResponse> response = authController.login(request);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(authService).login(request);
    }

    @Test
    void shouldRetrieveCurrentUser() {

        // Arrange
        Integer userId = 12;
        LocalDateTime date = LocalDateTime.of(2026, 12, 13, 12, 0);

        UserResponse expectedResponse = new UserResponse(
                userId,
                "Test User",
                "test@example.com",
                date,
                date
        );

        when(jwt.getSubject()).thenReturn("12");
        when(authService.getCurrentUser(userId)).thenReturn(expectedResponse);

        // Act
        ResponseEntity<UserResponse> response = authController.me(jwt);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(authService).getCurrentUser(userId);
    }
}
