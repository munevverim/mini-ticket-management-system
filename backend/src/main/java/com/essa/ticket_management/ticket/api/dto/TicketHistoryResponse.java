package com.essa.ticket_management.ticket.api.dto;

import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;

import java.time.Instant;

public record TicketHistoryResponse(Long id, TicketHistoryEventType eventType, TicketUserResponse actor,
                                    String oldValue, String newValue, String details, Instant occurredAt) {
}
