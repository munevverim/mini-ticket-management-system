package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class TicketTest {
    private final User creator = mock(User.class);

    @Test void newTicketStartsOpenAndUnassigned(){
        Ticket ticket=new Ticket("Title","Description",TicketPriority.MEDIUM,creator);
        assertEquals(TicketStatus.OPEN,ticket.getStatus()); assertNull(ticket.getAssignedTo());
    }
    @Test void followsRequiredStatusOrder(){
        Ticket ticket=new Ticket("Title","Description",TicketPriority.MEDIUM,creator);
        ticket.assignTo(mock(User.class));
        ticket.changeStatus(TicketStatus.IN_PROGRESS); ticket.changeStatus(TicketStatus.RESOLVED);
        assertEquals(TicketStatus.RESOLVED,ticket.getStatus());
    }
    @Test void rejectsInvalidStatusTransition(){
        Ticket ticket=new Ticket("Title","Description",TicketPriority.MEDIUM,creator);
        assertThrows(InvalidTicketStatusTransitionException.class,()->ticket.changeStatus(TicketStatus.RESOLVED));
    }
    @Test void unassignedTicketCannotBeTakenIntoProgress(){
        Ticket ticket=new Ticket("Title","Description",TicketPriority.MEDIUM,creator);
        assertThrows(TicketAssignmentRequiredException.class,()->ticket.changeStatus(TicketStatus.IN_PROGRESS));
        assertEquals(TicketStatus.OPEN,ticket.getStatus());
    }
    @Test void closedTicketCannotBeUpdatedOrAssigned(){
        Ticket ticket=new Ticket("Title","Description",TicketPriority.MEDIUM,creator);
        ticket.assignTo(mock(User.class)); ticket.changeStatus(TicketStatus.IN_PROGRESS);
        ticket.changeStatus(TicketStatus.RESOLVED); ticket.changeStatus(TicketStatus.CLOSED);
        assertThrows(TicketClosedException.class,()->ticket.update("New","New description",TicketPriority.HIGH));
        assertThrows(TicketClosedException.class,()->ticket.assignTo(mock(User.class)));
    }
    @Test void highAndCriticalPrioritiesRequireAttentionLog(){
        assertTrue(TicketPriority.HIGH.requiresAttentionLog()); assertTrue(TicketPriority.CRITICAL.requiresAttentionLog());
        assertFalse(TicketPriority.MEDIUM.requiresAttentionLog());
    }
}
