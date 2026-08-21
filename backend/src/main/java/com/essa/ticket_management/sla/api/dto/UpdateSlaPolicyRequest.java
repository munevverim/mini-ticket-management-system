package com.essa.ticket_management.sla.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record UpdateSlaPolicyRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull @Positive Long responseTargetSeconds,
        @NotNull @Positive Long resolutionTargetSeconds,
        Long calendarId
) {}
