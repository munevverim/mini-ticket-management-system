package com.essa.ticket_management.ticket.api.dto;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import jakarta.validation.constraints.NotNull;
public record ChangeTicketStatusRequest(@NotNull TicketStatus status) {}
