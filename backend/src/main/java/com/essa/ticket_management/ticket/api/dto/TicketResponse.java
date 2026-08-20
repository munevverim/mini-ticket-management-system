package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.*;
import java.time.Instant;
import java.util.List;
public record TicketResponse(Long id, String title, String description, TicketStatus status,
                             TicketPriority priority, TicketCategoryResponse category,
                             TicketSubcategoryResponse subcategory, TicketUserResponse createdBy,
                             List<TicketUserResponse> assignees, Instant createdAt, Instant updatedAt) {}
