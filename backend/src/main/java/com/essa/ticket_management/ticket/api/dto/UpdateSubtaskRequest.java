package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateSubtaskRequest(@NotBlank @Size(max = 200) String title,
                                   @Size(max = 1000) String description) {
}
