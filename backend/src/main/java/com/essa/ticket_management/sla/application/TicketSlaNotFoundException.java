package com.essa.ticket_management.sla.application;

public class TicketSlaNotFoundException extends IllegalStateException {
    public TicketSlaNotFoundException(Long ticketId) {
        super("No SLA tracking record found for ticket " + ticketId);
    }
}
