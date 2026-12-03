package com.chatop.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

public record RentalResponse(

    Integer id,
    String name,
    BigDecimal surface,
    BigDecimal price,
    String picture,
    String description,

    @JsonProperty("owner_id")
    Integer ownerId,

    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy/MM/dd")
    LocalDateTime createdAt,

    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy/MM/dd")
    LocalDateTime updatedAt

) {
}
