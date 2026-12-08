package com.chatop.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.chatop.dto.HttpErrorResponse;
import com.chatop.dto.UserResponse;
import com.chatop.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Contrôleur REST chargé de la consultation
 * des informations des utilisateurs.
 */
@RestController
@RequestMapping("/api/user")
@Tag(name = "Utilisateurs",
     description = "Consultation des informations des utilisateurs")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * Initialise le contrôleur avec le service de gestion des utilisateurs.
     *
     * @param userService service chargé de la gestion des utilisateurs
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Récupère les informations d'un utilisateur à partir de son identifiant,
     * sans exposer son mot de passe.
     *
     * @param id identifiant unique de l'utilisateur
     * @return informations de l'utilisateur
     */
    @Operation(
            summary = "Consulter un utilisateur",
            description = "Retourne les informations d'un utilisateur "
                        + "par son identifiant, sans exposer son mot de passe")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                         description = "Utilisateur récupéré"),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content),
            @ApiResponse(responseCode = "404",
                         description = "Utilisateur introuvable",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(
            @Parameter(description = "Identifiant de l'utilisateur", example = "8")
            @PathVariable("id") Integer id) {

        return ResponseEntity.ok(userService.getUserById(id));
    }
}
