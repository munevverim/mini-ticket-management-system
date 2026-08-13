package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.*;
public record TicketFilter(String search, TicketStatus status, TicketPriority priority,
                           Long assignedTo, Long createdBy) {}
