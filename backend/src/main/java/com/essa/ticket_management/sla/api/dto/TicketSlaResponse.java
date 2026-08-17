package com.essa.ticket_management.sla.api.dto;

import com.essa.ticket_management.sla.domain.SlaState;

import java.time.Instant;

public record TicketSlaResponse(
        SlaState responseState,
        Instant responseDueAt,
        Instant firstResponseAt,
        SlaState resolutionState,
        Instant resolutionDueAt,
        Instant resolvedAt
) {}
