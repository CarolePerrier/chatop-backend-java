package com.chatop.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;

import com.chatop.dto.MessageRequest;
import com.chatop.dto.MessageResponse;
import com.chatop.service.MessageService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MessageControllerTest {

    @Mock
    private MessageService messageService;

    @Mock
    private Jwt jwt;

    @InjectMocks
    private MessageController messageController;

    @Test
    void shouldSendMessage() {

        // Arrange
        Integer userId = 12;

        MessageRequest request = new MessageRequest(
                4,
                userId,
                "Bonjour, votre location est-elle disponible ?"
        );

        MessageResponse expectedResponse =
                new MessageResponse("Message send with success");

        when(jwt.getSubject()).thenReturn("12");

        when(messageService.sendMessage(request, userId))
                .thenReturn(expectedResponse);

        // Act
        ResponseEntity<MessageResponse> response =
                messageController.sendMessage(request, jwt);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(expectedResponse, response.getBody());

        verify(messageService).sendMessage(request, userId);
    }
}
