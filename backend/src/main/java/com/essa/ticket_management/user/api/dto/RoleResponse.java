package com.essa.ticket_management.user.api.dto;

import com.essa.ticket_management.user.domain.Permission;

import java.util.Set;

public record RoleResponse(Long id, String name, String description, boolean isDefault, Set<Permission> permissions) {}
