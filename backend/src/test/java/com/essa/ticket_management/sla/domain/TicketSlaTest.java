package com.essa.ticket_management.sla.domain;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TicketSlaTest {
    private final Ticket ticket = mock(Ticket.class);
    private final SlaPolicy policy = policy(2, 3600, 28800);
    private final Instant startedAt = Instant.parse("2026-08-17T09:00:00Z");

    @Test
    void snapshotsPolicyVersionAndTargetsWhenTrackingStarts() {
        TicketSla sla = new TicketSla(ticket, policy, startedAt);

        assertEquals(2, sla.getPolicyVersion());
        assertEquals(3600, sla.getResponseTargetSeconds());
        assertEquals(28800, sla.getResolutionTargetSeconds());
        assertEquals(startedAt.plusSeconds(3600), sla.getResponseDueAt());
        assertEquals(startedAt.plusSeconds(28800), sla.getResolutionDueAt());
    }

    @Test
    void recordsMetResolutionWithTheActor() {
        User actor = mock(User.class);
        TicketSla sla = new TicketSla(ticket, policy, startedAt);

        sla.recordResolution(startedAt.plusSeconds(7200), actor);

        assertEquals(SlaState.MET, sla.getResolutionState());
        assertSame(actor, sla.getResolvedBy());
    }

    @Test
    void recordsLateResolutionAsBreached() {
        TicketSla sla = new TicketSla(ticket, policy, startedAt);

        sla.recordResolution(startedAt.plusSeconds(28801), mock(User.class));

        assertEquals(SlaState.BREACHED, sla.getResolutionState());
    }

    @Test
    void warningBecomesDueAfterEightyPercentAndIsOnlyMarkedOnce() {
        TicketSla sla = new TicketSla(ticket, policy, startedAt);

        assertFalse(sla.responseWarningDue(startedAt.plusSeconds(2879), 0.8));
        assertTrue(sla.responseWarningDue(startedAt.plusSeconds(2880), 0.8));

        sla.markResponseWarningSent(startedAt.plusSeconds(2880));
        assertFalse(sla.responseWarningDue(startedAt.plusSeconds(3000), 0.8));
    }

    @Test
    void breachNotificationIsIdempotent() {
        TicketSla sla = new TicketSla(ticket, policy, startedAt);
        Instant afterDeadline = startedAt.plusSeconds(3601);

        assertTrue(sla.markResponseBreached(afterDeadline));
        assertFalse(sla.markResponseBreached(afterDeadline.plusSeconds(1)));
        assertFalse(sla.responseWarningDue(afterDeadline.plusSeconds(1), 0.8));
        assertEquals(SlaState.BREACHED, sla.getResponseState());
    }

    private SlaPolicy policy(int version, long responseSeconds, long resolutionSeconds) {
        SlaPolicy policy = mock(SlaPolicy.class);
        when(policy.getVersion()).thenReturn(version);
        when(policy.getResponseTargetSeconds()).thenReturn(responseSeconds);
        when(policy.getResolutionTargetSeconds()).thenReturn(resolutionSeconds);
        return policy;
    }
}
