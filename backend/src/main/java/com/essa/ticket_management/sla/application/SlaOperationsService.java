package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.api.dto.SlaOperationsResponse;
import com.essa.ticket_management.sla.domain.SlaOperationalState;
import com.essa.ticket_management.sla.domain.SlaPhase;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SlaOperationsService {
    private static final String ROWS_SQL = """
            WITH sla_rows AS (
                SELECT t.id ticket_id, t.title, t.priority, t.status ticket_status,
                       c.id category_id, c.name category_name,
                       'RESPONSE' sla_phase, s.response_due_at due_at,
                       s.first_response_at completed_at, s.response_state stored_state,
                       s.started_at + s.response_target_seconds * interval '0.8 second' warning_at
                FROM ticket_slas s
                JOIN tickets t ON t.id=s.ticket_id
                JOIN ticket_categories c ON c.id=t.category_id
                UNION ALL
                SELECT t.id, t.title, t.priority, t.status,
                       c.id, c.name,
                       'RESOLUTION', s.resolution_due_at,
                       s.resolved_at, s.resolution_state,
                       s.started_at + s.resolution_target_seconds * interval '0.8 second'
                FROM ticket_slas s
                JOIN tickets t ON t.id=s.ticket_id
                JOIN ticket_categories c ON c.id=t.category_id
            ), classified AS (
                SELECT *, CASE
                    WHEN stored_state='BREACHED' OR (completed_at IS NULL AND due_at<=:now) THEN 'BREACHED'
                    WHEN stored_state='MET' THEN 'MET'
                    WHEN completed_at IS NULL AND warning_at<=:now THEN 'WARNING'
                    ELSE 'ON_TRACK' END operational_state
                FROM sla_rows
            )
            """;

    private final NamedParameterJdbcTemplate jdbc;
    private final Clock clock;

    @Transactional(readOnly = true)
    public SlaOperationsResponse get(String search, SlaOperationalState state, SlaPhase phase,
                                     TicketPriority priority, TicketStatus ticketStatus,
                                     UUID assigneeId, boolean unassigned, Long categoryId, int page, int size) {
        Instant now = clock.instant();
        MapSqlParameterSource params = new MapSqlParameterSource("now", Timestamp.from(now))
                .addValue("limit", size).addValue("offset", (long) page * size);
        String filters = filters(search, state, phase, priority, ticketStatus, assigneeId, unassigned, categoryId, params);

        long total = jdbc.queryForObject(ROWS_SQL + "SELECT COUNT(*) FROM classified WHERE " + filters,
                params, Long.class);
        List<SlaOperationsResponse.Item> items = jdbc.query(ROWS_SQL + """
                SELECT * FROM classified WHERE %s
                ORDER BY CASE operational_state WHEN 'BREACHED' THEN 1 WHEN 'WARNING' THEN 2
                         WHEN 'ON_TRACK' THEN 3 ELSE 4 END, due_at, ticket_id
                LIMIT :limit OFFSET :offset
                """.formatted(filters), params, (rs, rowNum) -> {
            Instant dueAt = rs.getTimestamp("due_at").toInstant();
            var completedTimestamp = rs.getTimestamp("completed_at");
            return new SlaOperationsResponse.Item(rs.getLong("ticket_id"), rs.getString("title"),
                    TicketPriority.valueOf(rs.getString("priority")), TicketStatus.valueOf(rs.getString("ticket_status")),
                    rs.getString("category_name"), List.of(), SlaPhase.valueOf(rs.getString("sla_phase")),
                    SlaOperationalState.valueOf(rs.getString("operational_state")), dueAt,
                    completedTimestamp == null ? null : completedTimestamp.toInstant(),
                    dueAt.getEpochSecond() - now.getEpochSecond());
        });
        items = attachAssignees(items);

        MapSqlParameterSource summaryParams = new MapSqlParameterSource("now", Timestamp.from(now));
        String summaryFilters = filters(search, null, phase, priority, ticketStatus, assigneeId, unassigned, categoryId, summaryParams);
        var summary = jdbc.queryForMap(ROWS_SQL + """
                SELECT COUNT(*) FILTER (WHERE operational_state='BREACHED') breached,
                       COUNT(*) FILTER (WHERE operational_state='WARNING') warning,
                       COUNT(*) FILTER (WHERE operational_state='ON_TRACK') on_track,
                       COUNT(*) FILTER (WHERE operational_state='MET') met
                FROM classified WHERE %s
                """.formatted(summaryFilters), summaryParams);
        int totalPages = total == 0 ? 0 : (int) Math.ceil(total / (double) size);
        return new SlaOperationsResponse(new SlaOperationsResponse.Summary(
                number(summary, "breached"), number(summary, "warning"),
                number(summary, "on_track"), number(summary, "met")), items,
                page, size, total, totalPages, page == 0, page + 1 >= totalPages);
    }

    private List<SlaOperationsResponse.Item> attachAssignees(List<SlaOperationsResponse.Item> items) {
        List<Long> ticketIds = items.stream().map(SlaOperationsResponse.Item::ticketId).distinct().toList();
        if (ticketIds.isEmpty()) return items;
        Map<Long, List<TicketUserResponse>> assigneesByTicket = jdbc.query("""
                SELECT ta.ticket_id, u.id, u.name, u.surname, u.email
                FROM ticket_assignees ta JOIN users u ON u.id=ta.user_id
                WHERE ta.ticket_id IN (:ticketIds)
                ORDER BY u.name, u.surname
                """, new MapSqlParameterSource("ticketIds", ticketIds), rs -> {
            Map<Long, List<TicketUserResponse>> result = new LinkedHashMap<>();
            while (rs.next()) {
                result.computeIfAbsent(rs.getLong("ticket_id"), key -> new ArrayList<>())
                        .add(new TicketUserResponse(rs.getObject("id", UUID.class),
                                rs.getString("name"), rs.getString("surname"), rs.getString("email")));
            }
            return result;
        });
        return items.stream().map(item -> new SlaOperationsResponse.Item(item.ticketId(), item.title(), item.priority(),
                item.ticketStatus(), item.categoryName(), assigneesByTicket.getOrDefault(item.ticketId(), List.of()),
                item.slaPhase(), item.operationalState(), item.dueAt(), item.completedAt(), item.remainingSeconds())).toList();
    }

    private String filters(String search, SlaOperationalState state, SlaPhase phase,
                           TicketPriority priority, TicketStatus ticketStatus,
                           UUID assigneeId, boolean unassigned, Long categoryId, MapSqlParameterSource params) {
        StringBuilder sql = new StringBuilder("1=1");
        if (search != null && !search.isBlank()) {
            sql.append(" AND (LOWER(title) LIKE :search OR CAST(ticket_id AS TEXT) LIKE :search)");
            params.addValue("search", "%" + search.trim().toLowerCase() + "%");
        }
        if (state != null) { sql.append(" AND operational_state=:state"); params.addValue("state", state.name()); }
        if (phase != null) { sql.append(" AND sla_phase=:phase"); params.addValue("phase", phase.name()); }
        if (priority != null) { sql.append(" AND priority=:priority"); params.addValue("priority", priority.name()); }
        if (ticketStatus != null) { sql.append(" AND ticket_status=:ticketStatus"); params.addValue("ticketStatus", ticketStatus.name()); }
        if (assigneeId != null) {
            sql.append(" AND EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=ticket_id AND ta.user_id=:assigneeId)");
            params.addValue("assigneeId", assigneeId);
        }
        if (unassigned) sql.append(" AND NOT EXISTS (SELECT 1 FROM ticket_assignees ta WHERE ta.ticket_id=ticket_id)");
        if (categoryId != null) { sql.append(" AND category_id=:categoryId"); params.addValue("categoryId", categoryId); }
        return sql.toString();
    }

    private long number(java.util.Map<String, Object> row, String key) {
        return ((Number) row.get(key)).longValue();
    }
}
