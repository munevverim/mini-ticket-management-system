package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.domain.TicketSla;
import com.essa.ticket_management.sla.api.dto.TicketSlaResponse;
import com.essa.ticket_management.sla.infrastructure.persistence.SlaPolicyRepository;
import com.essa.ticket_management.sla.infrastructure.persistence.TicketSlaRepository;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional
public class SlaTrackingService {
    private final SlaPolicyRepository policies;
    private final TicketSlaRepository ticketSlas;
    private final Clock clock;

    public TicketSla start(Ticket ticket) {
        Instant startedAt = ticket.getCreatedAt() == null ? clock.instant() : ticket.getCreatedAt();
        var policy = policies.findEffectivePolicy(ticket.getPriority(), startedAt)
                .orElseThrow(() -> new SlaPolicyNotFoundException(ticket.getPriority()));
        return ticketSlas.save(new TicketSla(ticket, policy, startedAt));
    }

    public void recordStatusTransition(Ticket ticket, TicketStatus target, User actor) {
        TicketSla sla = ticketSlas.findByTicketIdForUpdate(ticket.getId())
                .orElseThrow(() -> new TicketSlaNotFoundException(ticket.getId()));
        Instant occurredAt = clock.instant();
        switch (target) {
            case IN_PROGRESS -> sla.recordFirstResponse(occurredAt, actor);
            case RESOLVED -> sla.recordResolution(occurredAt, actor);
            case CLOSED -> sla.recordClosure(occurredAt, actor);
            case OPEN -> { }
        }
    }

    public void recordReopen(Ticket ticket, User actor) {
        TicketSla sla = ticketSlas.findByTicketIdForUpdate(ticket.getId())
                .orElseThrow(() -> new TicketSlaNotFoundException(ticket.getId()));
        Instant occurredAt = clock.instant();
        ticketSlas.archiveCurrentCycle(ticket.getId(), occurredAt, actor.getId());
        sla.startNewCycle(occurredAt);
    }

    @Transactional(readOnly = true)
    public TicketSlaResponse get(Long ticketId) {
        TicketSla sla = ticketSlas.findByTicketId(ticketId)
                .orElseThrow(() -> new TicketSlaNotFoundException(ticketId));
        return new TicketSlaResponse(sla.getResponseState(), sla.getResponseDueAt(), sla.getFirstResponseAt(),
                sla.getResolutionState(), sla.getResolutionDueAt(), sla.getResolvedAt());
    }
}
