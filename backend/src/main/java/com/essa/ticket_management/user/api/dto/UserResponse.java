package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Role;
import java.util.UUID;

import java.time.Instant;

public record UserResponse(
        UUID id,
        String name,
        String surname,
        String email,
        Role role,
        Instant createdAt,
        Instant updatedAt
) {}
