package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(@NotNull Role role) {
}
