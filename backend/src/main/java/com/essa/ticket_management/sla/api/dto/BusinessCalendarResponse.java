package com.essa.ticket_management.sla.api.dto;

import java.time.LocalTime;
import java.util.List;

public record BusinessCalendarResponse(
        Long id, String name, String timezone,
        Long holidayCalendarId, String holidayCalendarName,
        List<HourEntry> hours
) {
    public record HourEntry(int dayOfWeek, LocalTime startTime, LocalTime endTime) {}
}
