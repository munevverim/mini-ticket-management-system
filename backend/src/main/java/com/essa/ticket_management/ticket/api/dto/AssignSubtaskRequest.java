package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AssignSubtaskRequest(@NotNull UUID userId) {
}
