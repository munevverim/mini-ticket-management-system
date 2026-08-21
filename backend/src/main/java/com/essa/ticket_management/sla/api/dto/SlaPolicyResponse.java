package com.essa.ticket_management.sla.api.dto;

import com.essa.ticket_management.ticket.domain.TicketPriority;

import java.time.Instant;

public record SlaPolicyResponse(
        Long id,
        String name,
        TicketPriority priority,
        int version,
        long responseTargetSeconds,
        long resolutionTargetSeconds,
        Instant effectiveFrom,
        Long calendarId,
        String calendarName
) {}
