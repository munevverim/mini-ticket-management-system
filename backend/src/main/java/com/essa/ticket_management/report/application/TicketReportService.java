package com.essa.ticket_management.report.application;

import com.essa.ticket_management.report.api.dto.TicketReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
    public TicketReportResponse getReport(LocalDate requestedFrom, LocalDate requestedTo, UUID assigneeId) {
        LocalDate to = requestedTo == null ? LocalDate.now(REPORT_ZONE) : requestedTo;
        LocalDate from = requestedFrom == null ? to.minusDays(29) : requestedFrom;
        if (from.isAfter(to) || from.plusYears(1).isBefore(to)) {
            throw new InvalidReportDateRangeException();
        }

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("from", Timestamp.from(from.atStartOfDay(REPORT_ZONE).toInstant()))
                .addValue("to", Timestamp.from(to.plusDays(1).atStartOfDay(REPORT_ZONE).toInstant()))
                .addValue("assigneeId", assigneeId)
                .addValue("filterAssignee", assigneeId != null);

        Map<String, Object> summaryRow = jdbc.queryForMap("""
                SELECT COUNT(*) total,
                       COUNT(*) FILTER (WHERE t.status='OPEN') open_count,
                       COUNT(*) FILTER (WHERE t.status='IN_PROGRESS') in_progress_count,
                       COUNT(*) FILTER (WHERE t.status='RESOLVED') resolved_count,
                       COUNT(*) FILTER (WHERE t.status='CLOSED') closed_count,
                       COUNT(*) FILTER (WHERE NOT EXISTS (SELECT 1 FROM ticket_assignees ta2 WHERE ta2.ticket_id=t.id)) unassigned_count,
                       COUNT(*) FILTER (WHERE t.priority IN ('HIGH','CRITICAL')) high_priority_count,
                       AVG(EXTRACT(EPOCH FROM (s.first_response_at-s.started_at))/3600.0)
                           FILTER (WHERE s.first_response_at IS NOT NULL) avg_first_response_hours,
                       AVG(EXTRACT(EPOCH FROM (s.resolved_at-s.started_at))/3600.0)
                           FILTER (WHERE s.resolved_at IS NOT NULL) avg_resolution_hours,
                       COUNT(*) FILTER (WHERE s.first_response_at IS NOT NULL) response_sla_measured,
                       COUNT(*) FILTER (WHERE s.response_state='MET') response_sla_met,
                       COUNT(*) FILTER (WHERE s.resolved_at IS NOT NULL) resolution_sla_measured,
                       COUNT(*) FILTER (WHERE s.resolution_state='MET') resolution_sla_met,
                       COUNT(*) FILTER (WHERE t.status<>'CLOSED' AND
                           ((s.first_response_at IS NULL AND CURRENT_TIMESTAMP>s.response_due_at) OR
                            (s.resolved_at IS NULL AND CURRENT_TIMESTAMP>s.resolution_due_at))) active_sla_breached
                FROM tickets t JOIN ticket_slas s ON s.ticket_id=t.id
                WHERE t.created_at>=:from AND t.created_at<:to
                  AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=t.id AND ta.user_id=:assigneeId))
                """, params);

        long total = number(summaryRow, "total").longValue();
        long closed = number(summaryRow, "closed_count").longValue();
        Double averageResponseHours = summaryRow.get("avg_first_response_hours") == null ? null
                : round(number(summaryRow, "avg_first_response_hours").doubleValue());
        Double averageHours = summaryRow.get("avg_resolution_hours") == null ? null
                : round(number(summaryRow, "avg_resolution_hours").doubleValue());
        long responseMeasured = number(summaryRow, "response_sla_measured").longValue();
        long responseMet = number(summaryRow, "response_sla_met").longValue();
        long resolutionMeasured = number(summaryRow, "resolution_sla_measured").longValue();
        long resolutionMet = number(summaryRow, "resolution_sla_met").longValue();
        var summary = new TicketReportResponse.Summary(total,
                number(summaryRow, "open_count").longValue(),
                number(summaryRow, "in_progress_count").longValue(),
                number(summaryRow, "resolved_count").longValue(), closed,
                number(summaryRow, "unassigned_count").longValue(),
                number(summaryRow, "high_priority_count").longValue(),
                total == 0 ? 0 : round(closed * 100.0 / total), averageResponseHours, averageHours,
                responseMeasured, responseMet, rate(responseMet, responseMeasured),
                resolutionMeasured, resolutionMet, rate(resolutionMet, resolutionMeasured),
                number(summaryRow, "active_sla_breached").longValue());

        List<TicketReportResponse.Distribution> byStatus = distributions("status", STATUSES, total, params);
        List<TicketReportResponse.Distribution> byPriority = distributions("priority", PRIORITIES, total, params);

        List<TicketReportResponse.DailyTrend> trend = jdbc.query("""
                WITH events AS (
                    SELECT (t.created_at AT TIME ZONE 'Europe/Istanbul')::date AS report_date, 1 created_count, 0 closed_count
                    FROM tickets t WHERE t.created_at>=:from AND t.created_at<:to
                      AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=t.id AND ta.user_id=:assigneeId))
                    UNION ALL
                    SELECT (s.closed_at AT TIME ZONE 'Europe/Istanbul')::date AS report_date, 0, 1
                    FROM tickets t JOIN ticket_slas s ON s.ticket_id=t.id
                    WHERE s.closed_at IS NOT NULL AND s.closed_at>=:from AND s.closed_at<:to
                      AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=t.id AND ta.user_id=:assigneeId))
                    UNION ALL
                    SELECT (c.closed_at AT TIME ZONE 'Europe/Istanbul')::date AS report_date, 0, 1
                    FROM tickets t JOIN ticket_sla_cycles c ON c.ticket_id=t.id
                    WHERE c.closed_at IS NOT NULL AND c.closed_at>=:from AND c.closed_at<:to
                      AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=t.id AND ta.user_id=:assigneeId))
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
                  AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=tickets.id AND ta.user_id=:assigneeId))
                GROUP BY bucket
                """, params, (rs, rowNum) -> new TicketReportResponse.AgingBucket(rs.getString("bucket"), rs.getLong("count")));

        List<TicketReportResponse.AssigneeWorkload> workload = jdbc.query("""
                SELECT u.id, CONCAT(u.name,' ',u.surname) full_name, COUNT(t.id) total,
                       COUNT(*) FILTER (WHERE t.status='OPEN') open_count,
                       COUNT(*) FILTER (WHERE t.status='IN_PROGRESS') in_progress_count,
                       COUNT(*) FILTER (WHERE t.status='RESOLVED') resolved_count,
                       COUNT(*) FILTER (WHERE t.status='CLOSED') closed_count
                FROM ticket_assignees ta JOIN tickets t ON t.id=ta.ticket_id JOIN users u ON u.id=ta.user_id
                WHERE t.created_at>=:from AND t.created_at<:to
                  AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta2 WHERE ta2.ticket_id=t.id AND ta2.user_id=:assigneeId))
                GROUP BY u.id,u.name,u.surname ORDER BY total DESC LIMIT 10
                """, params, (rs, rowNum) -> new TicketReportResponse.AssigneeWorkload(
                rs.getObject("id", UUID.class), rs.getString("full_name"), rs.getLong("total"),
                rs.getLong("open_count"), rs.getLong("in_progress_count"),
                rs.getLong("resolved_count"), rs.getLong("closed_count")));

        List<TicketReportResponse.OldestTicket> oldest = jdbc.query("""
                SELECT t.id,t.title,t.priority,t.status,
                       (SELECT string_agg(u.name || ' ' || u.surname, ', ')
                        FROM ticket_assignees ta JOIN users u ON u.id=ta.user_id
                        WHERE ta.ticket_id=t.id) assignee_name,
                       t.created_at,
                       CURRENT_DATE-(t.created_at AT TIME ZONE 'Europe/Istanbul')::date age_days
                FROM tickets t
                WHERE t.status<>'CLOSED' AND t.created_at>=:from AND t.created_at<:to
                  AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=t.id AND ta.user_id=:assigneeId))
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
                        "AND (:filterAssignee=false OR EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=tickets.id AND ta.user_id=:assigneeId)) GROUP BY " + column, params)
                .forEach(row -> counts.put((String) row.get("key"), ((Number) row.get("count")).longValue()));
        return keys.stream().map(key -> {
            long count = counts.getOrDefault(key, 0L);
            return new TicketReportResponse.Distribution(key, count, total == 0 ? 0 : round(count * 100.0 / total));
        }).toList();
    }

    private Number number(Map<String, Object> row, String key) { return (Number) row.get(key); }
    private static double round(double value) { return Math.round(value * 10.0) / 10.0; }
    private static double rate(long met, long measured) { return measured == 0 ? 0 : round(met * 100.0 / measured); }
}
