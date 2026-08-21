package com.essa.ticket_management.report.api.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record WorkloadReportResponse(
        LocalDate from,
        LocalDate to,
        List<PersonWorkload> workload
) {
    public record PersonWorkload(
            UUID userId, String name,
            long currentTotal, long currentOpen, long currentInProgress, long currentResolved, long currentClosed,
            long assignedInRange, long closedInRange, Double avgAssignmentHours
    ) {}
}
