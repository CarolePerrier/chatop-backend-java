package com.chatop.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import com.fasterxml.jackson.annotation.JsonFormat;

public record UserResponse(

    Integer id,
    String name,
    String email,

    @JsonProperty("created_at")
    @JsonFormat(pattern = "yyyy/MM/dd")
    LocalDateTime createdAt,

    @JsonProperty("updated_at")
    @JsonFormat(pattern = "yyyy/MM/dd")
    LocalDateTime updatedAt

) {
}
