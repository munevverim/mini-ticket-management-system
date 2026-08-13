package com.essa.ticket_management.ticket.domain;

public enum TicketPriority {
    LOW, MEDIUM, HIGH, CRITICAL;

    public boolean requiresAttentionLog() { return this == HIGH || this == CRITICAL; }
}
