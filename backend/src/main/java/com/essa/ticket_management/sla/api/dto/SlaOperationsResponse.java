package com.essa.ticket_management.sla.api.dto;

import com.essa.ticket_management.sla.domain.SlaOperationalState;
import com.essa.ticket_management.sla.domain.SlaPhase;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;

import java.time.Instant;
import java.util.List;

public record SlaOperationsResponse(
        Summary summary,
        List<Item> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public record Summary(long breached, long warning, long onTrack, long met) {}

    public record Item(
            Long ticketId,
            String title,
            TicketPriority priority,
            TicketStatus ticketStatus,
            String categoryName,
            List<TicketUserResponse> assignees,
            SlaPhase slaPhase,
            SlaOperationalState operationalState,
            Instant dueAt,
            Instant completedAt,
            long remainingSeconds
    ) {}
}
