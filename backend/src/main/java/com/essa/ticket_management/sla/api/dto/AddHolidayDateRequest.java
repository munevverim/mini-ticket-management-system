package com.essa.ticket_management.sla.api.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AddHolidayDateRequest(@NotNull LocalDate date, @Size(max = 100) String name) {}
