package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Permission;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

public record CurrentUserResponse(
        UUID id,
        String name,
        String surname,
        String email,
        RoleSummaryResponse role,
        Instant createdAt,
        Instant updatedAt,
        Set<Permission> permissions
) {}
