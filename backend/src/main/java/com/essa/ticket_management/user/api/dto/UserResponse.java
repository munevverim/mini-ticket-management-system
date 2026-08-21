package com.essa.ticket_management.user.api.dto;

import java.util.UUID;

import java.time.Instant;

public record UserResponse(
        UUID id,
        String name,
        String surname,
        String email,
        RoleSummaryResponse role,
        Instant createdAt,
        Instant updatedAt
) {}
