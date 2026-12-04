package com.chatop.dto;

public record HttpErrorResponse(
        String timestamp,
        int status,
        String error,
        String path
) {}
