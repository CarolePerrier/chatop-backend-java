package com.chatop.controller;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.chatop.dto.ErrorResponse;
import com.chatop.dto.HttpErrorResponse;
import com.chatop.dto.RentalResponse;
import com.chatop.dto.RentalsResponse;
import com.chatop.dto.RentalRequest;
import com.chatop.dto.RentalCreateSchema;
import com.chatop.dto.MessageResponse;
import com.chatop.service.RentalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Contrôleur REST chargé de la consultation, de la création
 * et de la modification des locations.
 */
@RestController
@RequestMapping("/api/rentals")
@Tag(
        name = "Locations",
        description = "Consultation, création et modification des locations")
@SecurityRequirement(name = "bearerAuth")
public class RentalController {

    private final RentalService rentalService;

    /**
     * Initialise le contrôleur avec le service de gestion des locations.
     *
     * @param rentalService service chargé de la gestion des locations
     */
    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /**
     * Récupère la liste de toutes les locations disponibles.
     *
     * @return réponse contenant la liste des locations
     */
    @Operation(
            summary = "Consulter toutes les locations",
            description = "Retourne la liste des locations disponibles")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                         description = "Liste des locations récupérée"),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content)
    })
    @GetMapping
    public RentalsResponse getAllRentals() {
        return rentalService.getAllRentals();
    }

    /**
     * Récupère les informations d'une location à partir de son identifiant.
     *
     * @param id identifiant unique de la location
     * @return informations détaillées de la location
     */
    @Operation(
            summary = "Consulter une location",
            description = "Retourne les informations d'une location par son identifiant")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                         description = "Location récupérée"),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content),
            @ApiResponse(responseCode = "404",
                         description = "Location introuvable",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class)))
    })
    @GetMapping("/{id}")
    public RentalResponse getRentalById(
            @Parameter(description = "Identifiant de la location", example = "2")
            @PathVariable Integer id) {

        return rentalService.getRentalById(id);
    }

    /**
     * Crée une nouvelle location avec une image et associe
     * l'utilisateur authentifié comme propriétaire.
     *
     * @param request données de création de la location
     * @param picture fichier image associé à la location
     * @param jwt jeton JWT permettant d'identifier le propriétaire
     * @return réponse contenant le message de confirmation de création
     */
    @Operation(
            summary = "Créer une location",
            description = "Crée une location avec une image et associe "
                        + "l'utilisateur authentifié comme propriétaire",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(
                                    implementation = RentalCreateSchema.class,
                                    requiredProperties = {
                                            "name",
                                            "surface",
                                            "price",
                                            "description",
                                            "picture"
                                    }
                            )
                    )
            )
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201",
                         description = "Location créée avec succès"),
            @ApiResponse(responseCode = "400",
                         description = "Données ou image invalides",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content),
            @ApiResponse(responseCode = "404",
                         description = "Utilisateur introuvable",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class)))
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public MessageResponse createRental(
            @Valid @ModelAttribute RentalRequest request,

            @RequestParam("picture") MultipartFile picture,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        Integer userId = Integer.valueOf(jwt.getSubject());

        return rentalService.createRental(request, picture, userId);
    }

    /**
     * Modifie une location existante à la demande de son propriétaire.
     * L'image existante est conservée.
     *
     * @param id identifiant unique de la location
     * @param request nouvelles données de la location
     * @param jwt jeton JWT permettant d'identifier l'utilisateur authentifié
     * @return réponse contenant le message de confirmation de modification
     */
    @Operation(
            summary = "Modifier une location",
            description = "Modifie les informations d'une location. "
                        + "Seul son propriétaire peut effectuer cette opération. "
                        + "L'image existante est conservée.")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                         description = "Location modifiée avec succès"),
            @ApiResponse(responseCode = "400",
                         description = "Données invalides",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                         description = "JWT absent ou invalide",
                         content = @Content),
            @ApiResponse(responseCode = "403",
                         description = "L'utilisateur n'est pas le propriétaire",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class))),
            @ApiResponse(responseCode = "404",
                         description = "Location introuvable",
                         content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = HttpErrorResponse.class)))
    })
    @PutMapping(
            value = "/{id}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse updateRental(
            @Parameter(description = "Identifiant de la location", example = "2")
            @PathVariable Integer id,

            @Valid @ModelAttribute RentalRequest request,

            @Parameter(hidden = true)
            @AuthenticationPrincipal Jwt jwt) {

        Integer userId = Integer.valueOf(jwt.getSubject());

        return rentalService.updateRental(id, request, userId);
    }
}
