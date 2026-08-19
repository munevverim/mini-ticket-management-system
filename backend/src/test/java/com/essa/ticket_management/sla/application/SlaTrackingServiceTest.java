package com.essa.ticket_management.sla.application;

import com.essa.ticket_management.sla.domain.*;
import com.essa.ticket_management.sla.infrastructure.persistence.*;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.*;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SlaTrackingServiceTest {
    @Mock SlaPolicyRepository policies;
    @Mock TicketSlaRepository ticketSlas;
    @Mock Ticket ticket;
    @Mock SlaPolicy policy;
    @Mock User actor;

    private final Instant now = Instant.parse("2026-08-17T09:00:00Z");

    @Test
    void startsTrackingWithEffectivePolicy() {
        when(ticket.getPriority()).thenReturn(TicketPriority.HIGH);
        when(ticket.getCreatedAt()).thenReturn(now);
        when(policies.findEffectivePolicy(TicketPriority.HIGH, now)).thenReturn(Optional.of(policy));
        when(policy.getVersion()).thenReturn(1);
        when(policy.getResponseTargetSeconds()).thenReturn(3600L);
        when(policy.getResolutionTargetSeconds()).thenReturn(28800L);
        SlaTrackingService service = service();

        service.start(ticket);

        verify(ticketSlas).save(any(TicketSla.class));
    }

    @Test
    void rejectsTicketWhenNoEffectivePolicyExists() {
        when(ticket.getPriority()).thenReturn(TicketPriority.HIGH);
        when(ticket.getCreatedAt()).thenReturn(now);
        when(policies.findEffectivePolicy(TicketPriority.HIGH, now)).thenReturn(Optional.empty());

        assertThrows(SlaPolicyNotFoundException.class, () -> service().start(ticket));
    }

    @Test
    void recordsResolutionOnLockedSlaRecord() {
        TicketSla sla = mock(TicketSla.class);
        Long ticketId = 1L;
        when(ticket.getId()).thenReturn(ticketId);
        when(ticketSlas.findByTicketIdForUpdate(ticketId)).thenReturn(Optional.of(sla));

        service().recordStatusTransition(ticket, TicketStatus.RESOLVED, actor);

        verify(sla).recordResolution(now, actor);
    }

    @Test
    void archivesPreviousCycleAndStartsNewCycleWhenTicketReopens() {
        TicketSla sla = mock(TicketSla.class);
        UUID actorId = UUID.randomUUID();
        when(ticket.getId()).thenReturn(1L);
        when(actor.getId()).thenReturn(actorId);
        when(ticketSlas.findByTicketIdForUpdate(1L)).thenReturn(Optional.of(sla));

        service().recordReopen(ticket, actor);

        verify(ticketSlas).archiveCurrentCycle(1L, now, actorId);
        verify(sla).startNewCycle(now);
    }

    private SlaTrackingService service() {
        return new SlaTrackingService(policies, ticketSlas, Clock.fixed(now, ZoneOffset.UTC));
    }
}
