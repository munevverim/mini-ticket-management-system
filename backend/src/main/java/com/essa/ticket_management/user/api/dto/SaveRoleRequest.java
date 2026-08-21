package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Permission;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record SaveRoleRequest(
        @NotBlank @Size(max = 50) String name,
        @Size(max = 200) String description,
        @NotNull Set<Permission> permissions
) {}
