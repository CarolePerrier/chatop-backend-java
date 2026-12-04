package com.chatop.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Formulaire de création d'une location")
public record RentalCreateSchema(

        @Schema(example = "Maison avec jardin")
        String name,

        @Schema(example = "120")
        BigDecimal surface,

        @Schema(example = "850")
        BigDecimal price,

        @Schema(example = "Belle maison avec terrasse")
        String description,

        @Schema(
                description = "Image de la location",
                type = "string",
                format = "binary")
        String picture

) {}
