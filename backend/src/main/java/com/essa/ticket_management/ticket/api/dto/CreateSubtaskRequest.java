package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record CreateSubtaskRequest(
        @NotBlank @Size(max = 200) String title,
        @Size(max = 1000) String description,
        UUID assigneeId
) {
}
