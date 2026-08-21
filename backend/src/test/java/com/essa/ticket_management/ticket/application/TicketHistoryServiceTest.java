package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketHistory;
import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketHistoryRepository;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketHistoryServiceTest {
    @Mock TicketHistoryRepository history;
    @Mock Clock clock;
    @Mock EntityManager entityManager;
    @InjectMocks TicketHistoryService service;

    @Test
    void recordsReopenWithStatusTransitionAndReason() {
        Instant occurredAt = Instant.parse("2026-08-18T08:00:00Z");
        Ticket ticket = mock(Ticket.class);
        User actor = mock(User.class);
        when(ticket.getId()).thenReturn(42L);
        when(ticket.getTitle()).thenReturn("Connection issue");
        when(clock.instant()).thenReturn(occurredAt);

        service.recordReopen(ticket, actor, "Issue continues");

        ArgumentCaptor<TicketHistory> captor = ArgumentCaptor.forClass(TicketHistory.class);
        verify(history).save(captor.capture());
        TicketHistory event = captor.getValue();
        assertEquals(TicketHistoryEventType.REOPENED, event.getEventType());
        assertEquals("CLOSED", event.getOldValue());
        assertEquals("OPEN", event.getNewValue());
        assertEquals("Issue continues", event.getDetails());
        assertEquals(occurredAt, event.getOccurredAt());
    }

    @Test
    void existingRecordMethodLeavesDetailsEmpty() {
        Ticket ticket = mock(Ticket.class);
        User actor = mock(User.class);
        when(clock.instant()).thenReturn(Instant.EPOCH);

        service.record(ticket, actor, TicketHistoryEventType.UPDATED, "old", "new");

        ArgumentCaptor<TicketHistory> captor = ArgumentCaptor.forClass(TicketHistory.class);
        verify(history).save(captor.capture());
        assertNull(captor.getValue().getDetails());
    }
}
