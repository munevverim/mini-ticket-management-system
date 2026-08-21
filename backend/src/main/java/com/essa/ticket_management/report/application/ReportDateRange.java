package com.essa.ticket_management.report.application;

import java.time.LocalDate;
import java.time.ZoneId;

record ReportDateRange(LocalDate from, LocalDate to) {
    private static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    static ReportDateRange resolve(LocalDate requestedFrom, LocalDate requestedTo) {
        LocalDate to = requestedTo == null ? LocalDate.now(ZONE) : requestedTo;
        LocalDate from = requestedFrom == null ? to.minusDays(29) : requestedFrom;
        if (from.isAfter(to) || from.plusYears(1).isBefore(to)) {
            throw new InvalidReportDateRangeException();
        }
        return new ReportDateRange(from, to);
    }

    java.sql.Timestamp fromTimestamp() { return java.sql.Timestamp.from(from.atStartOfDay(ZONE).toInstant()); }
    java.sql.Timestamp toTimestamp() { return java.sql.Timestamp.from(to.plusDays(1).atStartOfDay(ZONE).toInstant()); }
}
