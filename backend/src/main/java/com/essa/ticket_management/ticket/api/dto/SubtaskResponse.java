package com.essa.ticket_management.ticket.api.dto;

import com.essa.ticket_management.ticket.domain.SubtaskStatus;

import java.time.Instant;

public record SubtaskResponse(
        Long id,
        Long ticketId,
        String title,
        String description,
        SubtaskStatus status,
        TicketUserResponse createdBy,
        TicketUserResponse assignedTo,
        Instant completedAt,
        Instant createdAt,
        Instant updatedAt
) {
}
