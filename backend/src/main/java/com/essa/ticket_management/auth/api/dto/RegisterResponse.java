package com.essa.ticket_management.auth.api.dto;

import com.essa.ticket_management.user.domain.Role;

public record RegisterResponse(Long id, String name, String surname, String email, Role role) {}
