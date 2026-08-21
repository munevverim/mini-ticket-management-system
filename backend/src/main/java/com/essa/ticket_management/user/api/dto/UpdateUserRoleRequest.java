package com.essa.ticket_management.user.api.dto;

import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(@NotNull Long roleId) {
}
