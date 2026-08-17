package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.*;
import java.util.UUID;
public record TicketFilter(String search, TicketStatus status, TicketPriority priority,
                           UUID assignedTo, UUID createdBy) {}
