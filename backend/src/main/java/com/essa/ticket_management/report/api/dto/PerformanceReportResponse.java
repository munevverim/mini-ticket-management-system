package com.essa.ticket_management.report.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record PerformanceReportResponse(
        LocalDate from,
        LocalDate to,
        List<PersonPerformance> performance
) {
    public record PersonPerformance(
            UUID userId, String name,
            long responsesGiven, Double avgResponseHours, long responseMet, double responseMetRate,
            long resolutionsGiven, Double avgResolutionHours, long resolutionMet, double resolutionMetRate
    ) {}
}
