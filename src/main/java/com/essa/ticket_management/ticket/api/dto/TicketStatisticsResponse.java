package com.essa.ticket_management.ticket.api.dto;

import com.essa.ticket_management.ticket.domain.*;
import java.util.Map;

public record TicketStatisticsResponse(
        long total,
        Map<TicketStatus, Long> byStatus,
        Map<TicketPriority, PriorityStatistics> byPriority
) {
    public record PriorityStatistics(long count, double percentage) {}
}
