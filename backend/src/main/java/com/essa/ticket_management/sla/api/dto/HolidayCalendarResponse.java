package com.essa.ticket_management.sla.api.dto;

import java.time.LocalDate;
import java.util.List;

public record HolidayCalendarResponse(Long id, String name, List<DateEntry> dates) {
    public record DateEntry(Long id, LocalDate date, String name) {}
}
