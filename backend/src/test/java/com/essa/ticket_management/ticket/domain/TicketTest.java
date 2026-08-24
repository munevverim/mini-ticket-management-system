package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TicketTest {
    private final User creator = mock(User.class);
    private final TicketCategory category = mock(TicketCategory.class);
    private final TicketSubcategory subcategory = mock(TicketSubcategory.class);

    private Ticket ticket() {
        return new Ticket("Title", "Description", TicketPriority.MEDIUM, category, subcategory, creator);
    }

    @Test void newTicketStartsOpenAndUnassigned(){
        Ticket ticket=ticket();
        assertEquals(TicketStatus.OPEN,ticket.getStatus()); assertTrue(ticket.getAssignees().isEmpty());
    }
    @Test void followsRequiredStatusOrder(){
        Ticket ticket=ticket();
        ticket.assign(mock(User.class));
        ticket.changeStatus(TicketStatus.IN_PROGRESS); ticket.changeStatus(TicketStatus.RESOLVED);
        assertEquals(TicketStatus.RESOLVED,ticket.getStatus());
    }
    @Test void rejectsInvalidStatusTransition(){
        Ticket ticket=ticket();
        assertThrows(InvalidTicketStatusTransitionException.class,()->ticket.changeStatus(TicketStatus.RESOLVED));
    }
    @Test void unassignedTicketCannotBeTakenIntoProgress(){
        Ticket ticket=ticket();
        assertThrows(TicketAssignmentRequiredException.class,()->ticket.changeStatus(TicketStatus.IN_PROGRESS));
        assertEquals(TicketStatus.OPEN,ticket.getStatus());
    }
    @Test void closedTicketCannotBeUpdatedOrAssigned(){
        Ticket ticket=ticket();
        ticket.assign(mock(User.class)); ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.RESOLVED); ticket.changeStatus(TicketStatus.CLOSED);
        assertThrows(TicketClosedException.class,()->ticket.update("New","New description",TicketPriority.HIGH,category,subcategory));
        assertThrows(TicketClosedException.class,()->ticket.assign(mock(User.class)));
    }
    @Test void highAndCriticalPrioritiesRequireAttentionLog(){
        assertTrue(TicketPriority.HIGH.requiresAttentionLog()); assertTrue(TicketPriority.CRITICAL.requiresAttentionLog());
        assertFalse(TicketPriority.MEDIUM.requiresAttentionLog());
    }

    @Test void closedTicketCanBeReopenedAndKeepsItsAssignee(){
        Ticket ticket=ticket();
        User assignee=mock(User.class);
        ticket.assign(assignee); ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.RESOLVED); ticket.changeStatus(TicketStatus.CLOSED);

        ticket.reopen();

        assertEquals(TicketStatus.OPEN,ticket.getStatus());
        assertTrue(ticket.getAssignees().contains(assignee));
    }

    @Test void nonClosedTicketCannotBeReopened(){
        Ticket ticket=ticket();

        assertThrows(TicketReopenNotAllowedException.class,ticket::reopen);
        assertEquals(TicketStatus.OPEN,ticket.getStatus());
    }

    @Test void openTicketDoesNotAllowSubtaskToStart(){
        Ticket ticket=ticket();

        assertThrows(SubtaskRequiresTicketInProgressException.class,
                () -> ticket.ensureAllowsSubtaskTransition(SubtaskStatus.IN_PROGRESS, 10L, true));
    }

    @Test void subtaskMustBeAssignedBeforeItStarts(){
        Ticket ticket=ticket();
        ticket.assign(mock(User.class));
        ticket.changeStatus(TicketStatus.IN_PROGRESS);

        assertThrows(SubtaskAssignmentRequiredException.class,
                () -> ticket.ensureAllowsSubtaskTransition(SubtaskStatus.IN_PROGRESS, 10L, false));
        assertDoesNotThrow(() -> ticket.ensureAllowsSubtaskTransition(SubtaskStatus.IN_PROGRESS, 10L, true));
    }

    @Test void resolvedTicketDoesNotAllowSubtaskMutations(){
        Ticket ticket=ticket();
        ticket.assign(mock(User.class));
        ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.RESOLVED);

        assertThrows(SubtaskTicketNotEditableException.class, ticket::ensureSubtasksEditable);
    }
}
