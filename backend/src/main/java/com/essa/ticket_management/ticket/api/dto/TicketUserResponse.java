package com.essa.ticket_management.ticket.api.dto;
import java.util.UUID;
public record TicketUserResponse(UUID id, String name, String surname, String email) {}
