package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.*;
import java.time.Instant;
import java.util.UUID;
public record TicketResponse(Long id, String title, String description, TicketStatus status,
                             TicketPriority priority, TicketCategoryResponse category,
                             TicketSubcategoryResponse subcategory, TicketUserResponse createdBy,
                             TicketUserResponse assignedTo, Instant createdAt, Instant updatedAt) {}
