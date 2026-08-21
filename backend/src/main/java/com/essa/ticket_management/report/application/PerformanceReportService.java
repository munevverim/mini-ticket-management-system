package com.essa.ticket_management.report.application;

import com.essa.ticket_management.report.api.dto.PerformanceReportResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Per-person SLA performance, driven by ticket_slas.first_responded_by / resolved_by — who
 * actually did the responding and resolving, as opposed to who a ticket happens to be assigned
 * to (that's the workload report).
 */
@Service
@RequiredArgsConstructor
public class PerformanceReportService {
    private final NamedParameterJdbcTemplate jdbc;

    @Transactional(readOnly = true)
    public PerformanceReportResponse getReport(LocalDate requestedFrom, LocalDate requestedTo) {
        ReportDateRange range = ReportDateRange.resolve(requestedFrom, requestedTo);

        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("from", range.fromTimestamp())
                .addValue("to", range.toTimestamp());

        List<PerformanceReportResponse.PersonPerformance> performance = jdbc.query("""
                WITH responses AS (
                    SELECT s.first_responded_by AS user_id, COUNT(*) responses_given,
                           AVG(EXTRACT(EPOCH FROM (s.first_response_at-s.started_at))/3600.0) avg_response_hours,
                           COUNT(*) FILTER (WHERE s.response_state='MET') response_met
                    FROM ticket_slas s
                    WHERE s.first_responded_by IS NOT NULL
                      AND s.first_response_at>=:from AND s.first_response_at<:to
                    GROUP BY s.first_responded_by
                ),
                resolutions AS (
                    SELECT s.resolved_by AS user_id, COUNT(*) resolutions_given,
                           AVG(EXTRACT(EPOCH FROM (s.resolved_at-s.started_at))/3600.0) avg_resolution_hours,
                           COUNT(*) FILTER (WHERE s.resolution_state='MET') resolution_met
                    FROM ticket_slas s
                    WHERE s.resolved_by IS NOT NULL
                      AND s.resolved_at>=:from AND s.resolved_at<:to
                    GROUP BY s.resolved_by
                )
                SELECT u.id, CONCAT(u.name,' ',u.surname) full_name,
                       COALESCE(r.responses_given,0) responses_given, r.avg_response_hours,
                       COALESCE(r.response_met,0) response_met,
                       COALESCE(x.resolutions_given,0) resolutions_given, x.avg_resolution_hours,
                       COALESCE(x.resolution_met,0) resolution_met
                FROM users u
                LEFT JOIN responses r ON r.user_id=u.id
                LEFT JOIN resolutions x ON x.user_id=u.id
                WHERE COALESCE(r.responses_given,0)>0 OR COALESCE(x.resolutions_given,0)>0
                ORDER BY resolutions_given DESC, responses_given DESC
                LIMIT 10
                """, params, (rs, rowNum) -> {
            long responsesGiven = rs.getLong("responses_given");
            long responseMet = rs.getLong("response_met");
            long resolutionsGiven = rs.getLong("resolutions_given");
            long resolutionMet = rs.getLong("resolution_met");
            return new PerformanceReportResponse.PersonPerformance(
                    rs.getObject("id", UUID.class), rs.getString("full_name"),
                    responsesGiven, rs.getObject("avg_response_hours") == null ? null : round(rs.getDouble("avg_response_hours")),
                    responseMet, rate(responseMet, responsesGiven),
                    resolutionsGiven, rs.getObject("avg_resolution_hours") == null ? null : round(rs.getDouble("avg_resolution_hours")),
                    resolutionMet, rate(resolutionMet, resolutionsGiven));
        });

        return new PerformanceReportResponse(range.from(), range.to(), performance);
    }

    private static double round(double value) { return Math.round(value * 10.0) / 10.0; }
    private static double rate(long met, long measured) { return measured == 0 ? 0 : round(met * 100.0 / measured); }
}
