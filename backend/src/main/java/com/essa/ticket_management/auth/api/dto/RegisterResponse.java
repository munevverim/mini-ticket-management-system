package com.essa.ticket_management.auth.api.dto;

import com.essa.ticket_management.user.domain.Role;
import java.util.UUID;

public record RegisterResponse(UUID id, String name, String surname, String email, Role role) {}
