package com.essa.ticket_management.ticket.api.dto;

import com.essa.ticket_management.ticket.domain.SubtaskHistoryEventType;
import java.time.Instant;

public record SubtaskHistoryResponse(Long id, SubtaskHistoryEventType eventType, TicketUserResponse actor,
                                     String oldValue, String newValue, Instant occurredAt) {
}
