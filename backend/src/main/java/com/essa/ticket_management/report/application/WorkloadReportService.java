package com.essa.ticket_management.report.application;

import com.essa.ticket_management.report.api.dto.WorkloadReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Combines the live "who's assigned right now" state (ticket_assignees) with the historical
 * assignment-period ledger (ticket_assignment_history) so a person's current load and their
 * activity over the report's date range can be read side by side.
 */
@Service
@RequiredArgsConstructor
public class WorkloadReportService {
    private final NamedParameterJdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public WorkloadReportResponse getReport(LocalDate requestedFrom, LocalDate requestedTo) {
        ReportDateRange range = ReportDateRange.resolve(requestedFrom, requestedTo);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("from", range.fromTimestamp())
                .addValue("to", range.toTimestamp());

        List<WorkloadReportResponse.PersonWorkload> workload = jdbc.query("""
                WITH live AS (
                    SELECT ta.user_id, COUNT(t.id) total,
                           COUNT(*) FILTER (WHERE t.status='OPEN') open_count,
                           COUNT(*) FILTER (WHERE t.status='IN_PROGRESS') in_progress_count,
                           COUNT(*) FILTER (WHERE t.status='RESOLVED') resolved_count,
                           COUNT(*) FILTER (WHERE t.status='CLOSED') closed_count
                    FROM ticket_assignees ta JOIN tickets t ON t.id=ta.ticket_id
                    GROUP BY ta.user_id
                ),
                history AS (
                    SELECT user_id,
                           COUNT(*) assigned_in_range,
                           COUNT(*) FILTER (WHERE unassigned_at IS NOT NULL) closed_in_range,
                           AVG(EXTRACT(EPOCH FROM (unassigned_at-assigned_at))/3600.0)
                               FILTER (WHERE unassigned_at IS NOT NULL) avg_hours_held
                    FROM ticket_assignment_history
                    WHERE assigned_at>=:from AND assigned_at<:to
                    GROUP BY user_id
                )
                SELECT u.id, CONCAT(u.name,' ',u.surname) full_name,
                       COALESCE(live.total,0) current_total, COALESCE(live.open_count,0) current_open,
                       COALESCE(live.in_progress_count,0) current_in_progress,
                       COALESCE(live.resolved_count,0) current_resolved, COALESCE(live.closed_count,0) current_closed,
                       COALESCE(history.assigned_in_range,0) assigned_in_range,
                       COALESCE(history.closed_in_range,0) closed_in_range, history.avg_hours_held
                FROM users u
                LEFT JOIN live ON live.user_id=u.id
                LEFT JOIN history ON history.user_id=u.id
                WHERE COALESCE(live.total,0)>0 OR COALESCE(history.assigned_in_range,0)>0
                ORDER BY assigned_in_range DESC, current_total DESC
                LIMIT 10
                """, params, (rs, rowNum) -> new WorkloadReportResponse.PersonWorkload(
                rs.getObject("id", UUID.class), rs.getString("full_name"),
                rs.getLong("current_total"), rs.getLong("current_open"), rs.getLong("current_in_progress"),
                rs.getLong("current_resolved"), rs.getLong("current_closed"),
                rs.getLong("assigned_in_range"), rs.getLong("closed_in_range"),
                rs.getObject("avg_hours_held") == null ? null : round(rs.getDouble("avg_hours_held"))));

        return new WorkloadReportResponse(range.from(), range.to(), workload);
    }

    private static double round(double value) { return Math.round(value * 10.0) / 10.0; }
}
