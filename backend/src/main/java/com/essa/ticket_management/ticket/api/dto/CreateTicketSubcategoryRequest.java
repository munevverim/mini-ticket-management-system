package com.essa.ticket_management.ticket.api.dto;

import jakarta.validation.constraints.*;

public record CreateTicketSubcategoryRequest(
        @NotBlank @Size(max = 50) @Pattern(regexp = "^[A-Za-z0-9_-]+$") String code,
        @NotBlank @Size(max = 100) String name,
        @NotNull @PositiveOrZero Integer sortOrder
) {}
