package com.essa.ticket_management.sla.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateHolidayCalendarRequest(@NotBlank @Size(max = 100) String name) {}
