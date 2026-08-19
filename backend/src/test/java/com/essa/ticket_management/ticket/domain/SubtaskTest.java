package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.ticket.application.exception.InvalidSubtaskStatusTransitionException;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class SubtaskTest {
    private final Ticket ticket = mock(Ticket.class);
    private final User creator = mock(User.class);

    private Subtask subtask(User assignee) {
        return new Subtask(ticket, "İşletim sistemini kur", "Kurumsal ayarları uygula", creator, assignee);
    }

    @Test
    void newSubtaskStartsTodoAndKeepsGivenAssignee() {
        User assignee = mock(User.class);

        Subtask subtask = subtask(assignee);

        assertEquals(SubtaskStatus.TODO, subtask.getStatus());
        assertSame(ticket, subtask.getTicket());
        assertSame(creator, subtask.getCreatedBy());
        assertSame(assignee, subtask.getAssignedTo());
        assertNull(subtask.getCompletedAt());
    }

    @Test
    void subtaskMayStartUnassigned() {
        assertNull(subtask(null).getAssignedTo());
    }

    @Test
    void completedStatusRecordsCompletionTime() {
        Subtask subtask = subtask(null);
        Instant completedAt = Instant.parse("2026-08-18T10:00:00Z");

        subtask.changeStatus(SubtaskStatus.IN_PROGRESS, Instant.parse("2026-08-18T09:00:00Z"));
        subtask.changeStatus(SubtaskStatus.COMPLETED, completedAt);

        assertEquals(SubtaskStatus.COMPLETED, subtask.getStatus());
        assertEquals(completedAt, subtask.getCompletedAt());
    }

    @Test
    void reopeningCompletedSubtaskClearsCompletionTime() {
        Subtask subtask = subtask(null);
        subtask.changeStatus(SubtaskStatus.IN_PROGRESS, Instant.parse("2026-08-18T09:00:00Z"));
        subtask.changeStatus(SubtaskStatus.COMPLETED, Instant.parse("2026-08-18T10:00:00Z"));

        subtask.changeStatus(SubtaskStatus.IN_PROGRESS, Instant.parse("2026-08-18T11:00:00Z"));

        assertEquals(SubtaskStatus.IN_PROGRESS, subtask.getStatus());
        assertNull(subtask.getCompletedAt());
    }

    @Test
    void rejectsInvalidStatusTransitionWithoutChangingState() {
        Subtask subtask = subtask(null);

        assertThrows(InvalidSubtaskStatusTransitionException.class,
                () -> subtask.changeStatus(SubtaskStatus.TODO, Instant.now()));
        assertEquals(SubtaskStatus.TODO, subtask.getStatus());
    }

    @Test
    void todoSubtaskCannotSkipInProgressAndCompleteDirectly() {
        Subtask subtask = subtask(null);

        assertThrows(InvalidSubtaskStatusTransitionException.class,
                () -> subtask.changeStatus(SubtaskStatus.COMPLETED, Instant.now()));
        assertEquals(SubtaskStatus.TODO, subtask.getStatus());
    }

    @Test
    void onlyActiveStatusesBlockTicketClosure() {
        assertTrue(SubtaskStatus.TODO.blocksTicketClosure());
        assertTrue(SubtaskStatus.IN_PROGRESS.blocksTicketClosure());
        assertFalse(SubtaskStatus.COMPLETED.blocksTicketClosure());
        assertFalse(SubtaskStatus.CANCELLED.blocksTicketClosure());
    }
}
