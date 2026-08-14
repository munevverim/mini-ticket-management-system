package com.essa.ticket_management.report.application;

import com.essa.ticket_management.report.api.dto.TicketReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class TicketReportService {
    private static final ZoneId REPORT_ZONE = ZoneId.of("Europe/Istanbul");
    private static final List<String> STATUSES = List.of("OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED");
    private static final List<String> PRIORITIES = List.of("LOW", "MEDIUM", "HIGH", "CRITICAL");
    private final NamedParameterJdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public TicketReportResponse getReport(LocalDate requestedFrom, LocalDate requestedTo, Long assigneeId) {
        LocalDate to = requestedTo == null ? LocalDate.now(REPORT_ZONE) : requestedTo;
        LocalDate from = requestedFrom == null ? to.minusDays(29) : requestedFrom;
        if (from.isAfter(to) || from.plusYears(1).isBefore(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Rapor tarih aralığı en fazla bir yıl olabilir.");
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("from", Timestamp.from(from.atStartOfDay(REPORT_ZONE).toInstant()))
                .addValue("to", Timestamp.from(to.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant()))
                .addValue("assigneeId", assigneeId)
                .addValue("filterAssignee", assigneeId != null);

        Map<String, Object> summaryRow = jdbc.queryForMap("""
                SELECT COUNT(*) total,
                       COUNT(*) FILTER (WHERE status='OPEN') open_count,
                       COUNT(*) FILTER (WHERE status='IN_PROGRESS') in_progress_count,
                       COUNT(*) FILTER (WHERE status='RESOLVED') resolved_count,
                       COUNT(*) FILTER (WHERE status='CLOSED') closed_count,
                       COUNT(*) FILTER (WHERE assigned_to IS NULL) unassigned_count,
                       COUNT(*) FILTER (WHERE priority IN ('HIGH','CRITICAL')) high_priority_count,
                       AVG(EXTRACT(EPOCH FROM (updated_at-created_at))/3600.0) FILTER (WHERE status='CLOSED') avg_resolution_hours
                FROM tickets
                WHERE created_at>=:from AND created_at<:to
                  AND (:filterAssignee=false OR assigned_to=:assigneeId)
                """, params);

        long total = number(summaryRow, "total").longValue();
        long closed = number(summaryRow, "closed_count").longValue();
        Double averageHours = summaryRow.get("avg_resolution_hours") == null ? null
                : round(number(summaryRow, "avg_resolution_hours").doubleValue());
        var summary = new TicketReportResponse.Summary(total,
                number(summaryRow, "open_count").longValue(),
                number(summaryRow, "in_progress_count").longValue(),
                number(summaryRow, "resolved_count").longValue(), closed,
                number(summaryRow, "unassigned_count").longValue(),
                number(summaryRow, "high_priority_count").longValue(),
                total == 0 ? 0 : round(closed * 100.0 / total), averageHours);

        List<TicketReportResponse.Distribution> byStatus = distributions("status", STATUSES, total, params);
        List<TicketReportResponse.Distribution> byPriority = distributions("priority", PRIORITIES, total, params);

        List<TicketReportResponse.DailyTrend> trend = jdbc.query("""
                WITH events AS (
                    SELECT (created_at AT TIME ZONE 'Europe/Istanbul')::date AS report_date, 1 created_count, 0 closed_count
                    FROM tickets WHERE created_at>=:from AND created_at<:to
                      AND (:filterAssignee=false OR assigned_to=:assigneeId)
                    UNION ALL
                    SELECT (updated_at AT TIME ZONE 'Europe/Istanbul')::date AS report_date, 0, 1
                    FROM tickets WHERE status='CLOSED' AND updated_at>=:from AND updated_at<:to
                      AND (:filterAssignee=false OR assigned_to=:assigneeId)
                )
                SELECT report_date, SUM(created_count) created_count, SUM(closed_count) closed_count
                FROM events GROUP BY report_date ORDER BY report_date
                """, params, (rs, rowNum) -> new TicketReportResponse.DailyTrend(
                rs.getObject("report_date", LocalDate.class), rs.getLong("created_count"), rs.getLong("closed_count")));

        List<TicketReportResponse.AgingBucket> aging = jdbc.query("""
                SELECT CASE WHEN CURRENT_DATE-(created_at AT TIME ZONE 'Europe/Istanbul')::date<=1 THEN '0_1_DAYS'
                            WHEN CURRENT_DATE-(created_at AT TIME ZONE 'Europe/Istanbul')::date<=3 THEN '2_3_DAYS'
                            WHEN CURRENT_DATE-(created_at AT TIME ZONE 'Europe/Istanbul')::date<=7 THEN '4_7_DAYS'
                            ELSE 'OVER_7_DAYS' END bucket, COUNT(*) count
                FROM tickets WHERE status<>'CLOSED' AND created_at>=:from AND created_at<:to
                  AND (:filterAssignee=false OR assigned_to=:assigneeId)
                GROUP BY bucket
                """, params, (rs, rowNum) -> new TicketReportResponse.AgingBucket(rs.getString("bucket"), rs.getLong("count")));

        List<TicketReportResponse.AssigneeWorkload> workload = jdbc.query("""
                SELECT u.id, CONCAT(u.name,' ',u.surname) full_name, COUNT(t.id) total,
                       COUNT(*) FILTER (WHERE t.status='OPEN') open_count,
                       COUNT(*) FILTER (WHERE t.status='IN_PROGRESS') in_progress_count,
                       COUNT(*) FILTER (WHERE t.status='RESOLVED') resolved_count,
                       COUNT(*) FILTER (WHERE t.status='CLOSED') closed_count
                FROM tickets t JOIN users u ON u.id=t.assigned_to
                WHERE t.created_at>=:from AND t.created_at<:to
                  AND (:filterAssignee=false OR t.assigned_to=:assigneeId)
                GROUP BY u.id,u.name,u.surname ORDER BY total DESC LIMIT 10
                """, params, (rs, rowNum) -> new TicketReportResponse.AssigneeWorkload(
                rs.getLong("id"), rs.getString("full_name"), rs.getLong("total"),
                rs.getLong("open_count"), rs.getLong("in_progress_count"),
                rs.getLong("resolved_count"), rs.getLong("closed_count")));

        List<TicketReportResponse.OldestTicket> oldest = jdbc.query("""
                SELECT t.id,t.title,t.priority,t.status,CONCAT(u.name,' ',u.surname) assignee_name,t.created_at,
                       CURRENT_DATE-(t.created_at AT TIME ZONE 'Europe/Istanbul')::date age_days
                FROM tickets t LEFT JOIN users u ON u.id=t.assigned_to
                WHERE t.status<>'CLOSED' AND t.created_at>=:from AND t.created_at<:to
                  AND (:filterAssignee=false OR t.assigned_to=:assigneeId)
                ORDER BY t.created_at LIMIT 8
                """, params, (rs, rowNum) -> new TicketReportResponse.OldestTicket(
                rs.getLong("id"), rs.getString("title"), rs.getString("priority"), rs.getString("status"),
                rs.getString("assignee_name"), rs.getTimestamp("created_at").toInstant(), rs.getLong("age_days")));

        return new TicketReportResponse(from, to, summary, byStatus, byPriority, trend, aging, workload, oldest);
    }

    private List<TicketReportResponse.Distribution> distributions(String column, List<String> keys, long total,
                                                                   MapSqlParameterSource params) {
        Map<String, Long> counts = new HashMap<>();
        jdbc.queryForList("SELECT " + column + " key,COUNT(*) count FROM tickets WHERE created_at>=:from AND created_at<:to " +
                        "AND (:filterAssignee=false OR assigned_to=:assigneeId) GROUP BY " + column, params)
                .forEach(row -> counts.put((String) row.get("key"), ((Number) row.get("count")).longValue()));
        return keys.stream().map(key -> {
            long count = counts.getOrDefault(key, 0L);
            return new TicketReportResponse.Distribution(key, count, total == 0 ? 0 : round(count * 100.0 / total));
        }).toList();
    }

    private Number number(Map<String, Object> row, String key) { return (Number) row.get(key); }
    private static double round(double value) { return Math.round(value * 10.0) / 10.0; }
}
