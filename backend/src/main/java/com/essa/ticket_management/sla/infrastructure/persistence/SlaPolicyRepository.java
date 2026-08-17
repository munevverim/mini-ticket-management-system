package com.essa.ticket_management.sla.infrastructure.persistence;

import com.essa.ticket_management.sla.domain.SlaPolicy;
import com.essa.ticket_management.ticket.domain.TicketPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {
    @Query("""
            select p from SlaPolicy p
            where p.priority = :priority and p.active = true
              and p.effectiveFrom <= :at
              and (p.effectiveTo is null or p.effectiveTo > :at)
            order by p.version desc
            limit 1
            """)
    Optional<SlaPolicy> findEffectivePolicy(TicketPriority priority, Instant at);
}
