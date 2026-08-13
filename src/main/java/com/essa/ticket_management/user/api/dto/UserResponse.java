package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Role;

import java.time.Instant;

public record UserResponse(
        Long id,
        String name,
        String surname,
        String email,
        Role role,
        Instant createdAt,
        Instant updatedAt
) {}
