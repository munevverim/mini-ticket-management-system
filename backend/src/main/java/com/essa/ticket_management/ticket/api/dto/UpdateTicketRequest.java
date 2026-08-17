package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import jakarta.validation.constraints.*;
public record UpdateTicketRequest(@NotBlank @Size(max=200) String title,
                                  @NotBlank @Size(max=10000) String description,
                                  @NotNull TicketPriority priority,
                                  @NotNull Long categoryId,
                                  @NotNull Long subcategoryId) {}
