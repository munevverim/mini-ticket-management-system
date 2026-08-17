package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.ticket.domain.TicketPriority;

public class SlaPolicyNotFoundException extends IllegalStateException {
    public SlaPolicyNotFoundException(TicketPriority priority) {
        super("No active SLA policy found for priority " + priority);
    }
}
