package com.chatop.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatop.dto.AuthResponse;
import com.chatop.dto.ErrorResponse;
import com.chatop.dto.HttpErrorResponse;
import com.chatop.dto.RegisterRequest;
import com.chatop.dto.LoginRequest;
import com.chatop.dto.UserResponse;
import com.chatop.service.AuthService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Contrôleur REST chargé de l'inscription, de l'authentification
 * et de la consultation du profil utilisateur.
 */
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification",
     description = "Inscription, connexion et profil utilisateur")
public class AuthController {

    private final AuthService authService;

    /**
     * Initialise le contrôleur avec le service d'authentification.
     *
     * @param authService service chargé de la gestion de l'authentification
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Enregistre un nouvel utilisateur à partir des données d'inscription.
     *
     * @param request données d'inscription de l'utilisateur
     * @return réponse contenant le jeton JWT généré
     */
    @Operation(
            summary = "Créer un compte",
            description = "Enregistre un nouvel utilisateur et retourne un JWT")
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                         description = "Compte créé avec succès"),
            @ApiResponse(responseCode = "400",
                         description = "Données invalides ou email déjà utilisé",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(authService.register(request));
    }

    /**
     * Authentifie un utilisateur à partir de ses identifiants.
     *
     * @param request identifiants de connexion de l'utilisateur
     * @return réponse contenant le jeton JWT généré
     */
    @Operation(
            summary = "Se connecter",
            description = "Authentifie un utilisateur et retourne un JWT")
    @ApiResponses({
        @ApiResponse(responseCode = "200",
                         description = "Connexion réussie"),
        @ApiResponse(responseCode = "400",
                         description = "Données invalides",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
        @ApiResponse(responseCode = "401",
                         description = "Identifiants incorrects",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request) {

        return ResponseEntity.ok(authService.login(request));
    }

    /**
     * Récupère le profil de l'utilisateur authentifié à partir de son JWT.
     *
     * @param jwt jeton JWT de l'utilisateur authentifié
     * @return informations du profil utilisateur sans le mot de passe
     */
    @Operation(
            summary = "Consulter son profil",
            description = "Retourne les informations de l'utilisateur authentifié")
    @SecurityRequirement(name = "bearerAuth")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                         description = "Profil utilisateur récupéré"),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content),
            @ApiResponse(responseCode = "404",
                         description = "Utilisateur introuvable",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class)))
    })
    @GetMapping("/me")
    public ResponseEntity<UserResponse> me(
            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        Integer userId = Integer.valueOf(jwt.getSubject());

        return ResponseEntity.ok(authService.getCurrentUser(userId));
    }
}
