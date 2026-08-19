package com.essa.ticket_management.sla.infrastructure.persistence;

import com.essa.ticket_management.sla.domain.TicketSla;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.Pageable;

public interface TicketSlaRepository extends JpaRepository<TicketSla, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from TicketSla s where s.ticket.id = :ticketId")
    Optional<TicketSla> findByTicketIdForUpdate(Long ticketId);

    Optional<TicketSla> findByTicketId(Long ticketId);

    @Modifying
    @Query(value = """
            insert into ticket_sla_cycles
                (ticket_id, cycle_number, policy_id, policy_version,
                 response_target_seconds, resolution_target_seconds, started_at,
                 response_due_at, first_response_at, first_responded_by, response_state,
                 resolution_due_at, resolved_at, resolved_by, resolution_state,
                 closed_at, closed_by, reopened_at, reopened_by)
            select ticket_id, current_cycle, policy_id, policy_version,
                   response_target_seconds, resolution_target_seconds, started_at,
                   response_due_at, first_response_at, first_responded_by, response_state,
                   resolution_due_at, resolved_at, resolved_by, resolution_state,
                   closed_at, closed_by, :reopenedAt, :reopenedBy
            from ticket_slas where ticket_id=:ticketId
            """, nativeQuery = true)
    int archiveCurrentCycle(Long ticketId, Instant reopenedAt, java.util.UUID reopenedBy);

    @Query(value = """
            select s.* from ticket_slas s
            where (s.first_response_at is null and
                   ((s.response_warning_sent_at is null and
                     s.started_at + s.response_target_seconds * interval '0.8 second' <= :now)
                    or (s.response_breach_notified_at is null and s.response_due_at <= :now)))
               or (s.resolved_at is null and
                   ((s.resolution_warning_sent_at is null and
                     s.started_at + s.resolution_target_seconds * interval '0.75 second' <= :now)
                    or (s.resolution_critical_sent_at is null and
                     s.started_at + s.resolution_target_seconds * interval '0.9 second' <= :now)
                    or (s.resolution_breach_notified_at is null and s.resolution_due_at <= :now)))
            order by least(s.response_due_at, s.resolution_due_at)
            """, nativeQuery = true)
    List<TicketSla> findMonitoringCandidates(Instant now, Pageable pageable);
}
