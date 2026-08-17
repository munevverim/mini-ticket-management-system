package com.essa.ticket_management.report.api.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record TicketReportResponse(
        LocalDate from,
        LocalDate to,
        Summary summary,
        List<Distribution> byStatus,
        List<Distribution> byPriority,
        List<DailyTrend> dailyTrend,
        List<AgingBucket> aging,
        List<AssigneeWorkload> assigneeWorkload,
        List<OldestTicket> oldestOpenTickets
) {
    public record Summary(long total, long open, long inProgress, long resolved, long closed,
                          long unassigned, long highPriority, double closureRate,
                          Double averageFirstResponseHours, Double averageResolutionHours,
                          long responseSlaMeasured, long responseSlaMet, double responseSlaRate,
                          long resolutionSlaMeasured, long resolutionSlaMet, double resolutionSlaRate,
                          long activeSlaBreached) {}
    public record Distribution(String key, long count, double percentage) {}
    public record DailyTrend(LocalDate date, long created, long closed) {}
    public record AgingBucket(String key, long count) {}
    public record AssigneeWorkload(UUID userId, String name, long total, long open,
                                   long inProgress, long resolved, long closed) {}
    public record OldestTicket(Long id, String title, String priority, String status,
                               String assigneeName, Instant createdAt, long ageDays) {}
}
