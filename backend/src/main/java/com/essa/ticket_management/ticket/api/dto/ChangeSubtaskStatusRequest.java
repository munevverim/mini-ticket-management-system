package com.essa.ticket_management.ticket.api.dto;

import com.essa.ticket_management.ticket.domain.SubtaskStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeSubtaskStatusRequest(@NotNull SubtaskStatus status) {
}
