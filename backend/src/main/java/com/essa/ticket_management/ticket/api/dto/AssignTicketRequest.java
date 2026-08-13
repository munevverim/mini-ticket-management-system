package com.essa.ticket_management.ticket.api.dto;
import jakarta.validation.constraints.*;
public record AssignTicketRequest(@NotNull @Positive Long userId) {}
