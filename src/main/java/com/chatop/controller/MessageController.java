package com.chatop.controller;

import jakarta.validation.Valid;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatop.dto.ErrorResponse;
import com.chatop.dto.MessageRequest;
import com.chatop.dto.MessageResponse;
import com.chatop.service.MessageService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Contrôleur REST chargé de l'envoi des messages
 * concernant les locations.
 */
@RestController
@RequestMapping("/api/messages")
@Tag(name = "Messages", description = "Envoi de messages concernant les locations")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private static final Logger log = LoggerFactory.getLogger(MessageController.class);

    private final MessageService messageService;

    /**
     * Initialise le contrôleur avec le service de gestion des messages.
     *
     * @param messageService service chargé de la gestion des messages
     */
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /**
     * Enregistre un message concernant une location en vérifiant
     * que l'expéditeur correspond à l'utilisateur authentifié.
     *
     * @param request données du message à envoyer
     * @param jwt     jeton JWT permettant d'identifier l'expéditeur
     * @return réponse contenant le message de confirmation d'envoi
     */
    @Operation(summary = "Envoyer un message", description = "Enregistre un message concernant une location. "
            + "L'identifiant de l'expéditeur doit correspondre "
            + "à celui de l'utilisateur authentifié.")
    @ApiResponse(responseCode = "200", description = "Message envoyé avec succès")
    @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "JWT absent ou invalide", content = @Content)
    @ApiResponse(responseCode = "403", description = "Identité de l'expéditeur invalide", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "Location ou utilisateur introuvable", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @Valid @RequestBody MessageRequest request,

            @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {

        log.info("Received request to send a message");

        Integer userId = Integer.valueOf(jwt.getSubject());

        return ResponseEntity.ok(messageService.sendMessage(request, userId));
    }
}
