package com.essa.ticket_management.auth.api.dto;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn
) {}
