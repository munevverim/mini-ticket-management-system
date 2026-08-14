package com.essa.ticket_management.ticket.domain;

import java.time.Duration;

/**
 * Default SLA targets. Targets are copied onto each ticket at creation time so
 * later policy changes do not rewrite historical reporting.
 */
public final class SlaPolicy {
    private SlaPolicy() {}

    public static Duration firstResponseTarget(TicketPriority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofMinutes(15);
            case HIGH -> Duration.ofHours(1);
            case MEDIUM -> Duration.ofHours(4);
            case LOW -> Duration.ofHours(8);
        };
    }

    public static Duration resolutionTarget(TicketPriority priority) {
        return switch (priority) {
            case CRITICAL -> Duration.ofHours(4);
            case HIGH -> Duration.ofHours(8);
            case MEDIUM -> Duration.ofHours(24);
            case LOW -> Duration.ofHours(72);
        };
    }
}
