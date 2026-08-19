package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReopenTicketRequest(
        @NotBlank(message = "{validation.ticket.reopen-reason.required}")
        @Size(max = 1000, message = "{validation.ticket.reopen-reason.max-size}")
        String reason
) {
}
