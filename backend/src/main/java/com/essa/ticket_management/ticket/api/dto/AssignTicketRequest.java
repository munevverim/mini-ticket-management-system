package com.essa.ticket_management.ticket.api.dto;
import jakarta.validation.constraints.*;
import java.util.UUID;
public record AssignTicketRequest(@NotNull UUID userId) {}
