package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.TicketAccessForbiddenException;
import com.essa.ticket_management.ticket.application.exception.TicketClosedException;
import com.essa.ticket_management.ticket.application.exception.TicketOperationForbiddenException;
import com.essa.ticket_management.ticket.application.exception.TicketReopenForbiddenException;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.essa.ticket_management.TestRoles;
import static com.essa.ticket_management.TestIds.id;
import java.util.UUID;

class TicketAccessPolicyTest {
    private final TicketAccessPolicy policy=new TicketAccessPolicy();
    @Test void creatorAndAssigneeCanView(){Ticket ticket=mock(Ticket.class);User creator=user(id(1),TestRoles.user()),assignee=user(id(2),TestRoles.user());when(ticket.getCreatedBy()).thenReturn(creator);when(ticket.isAssignedTo(assignee)).thenReturn(true);assertTrue(policy.canView(ticket,creator));assertTrue(policy.canView(ticket,assignee));}
    @Test void managerCanViewUnrelatedTicket(){Ticket ticket=mock(Ticket.class);assertTrue(policy.canView(ticket,user(id(3),TestRoles.manager())));}
    @Test void unrelatedUserIsRejected(){Ticket ticket=mock(Ticket.class);User creator=user(id(1),TestRoles.user());User unrelated=user(id(2),TestRoles.user());when(ticket.getId()).thenReturn(9L);when(ticket.getCreatedBy()).thenReturn(creator);assertThrows(TicketAccessForbiddenException.class,()->policy.requireView(ticket,unrelated));}
    @Test void closedTicketCannotReceiveComment(){Ticket ticket=mock(Ticket.class);User creator=user(id(1),TestRoles.user());when(ticket.getCreatedBy()).thenReturn(creator);doThrow(new TicketClosedException(5L)).when(ticket).ensureEditable();assertThrows(TicketClosedException.class,()->policy.requireComment(ticket,creator));}
    @Test void creatorAndAdminCanUpdateButManagerCannot(){
        Ticket ticket=mock(Ticket.class); User creator=user(id(1),TestRoles.user()); when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getId()).thenReturn(9L);
        assertDoesNotThrow(()->policy.requireUpdate(ticket,creator));
        assertDoesNotThrow(()->policy.requireUpdate(ticket,user(id(2),TestRoles.admin())));
        assertThrows(TicketOperationForbiddenException.class,()->policy.requireUpdate(ticket,user(id(3),TestRoles.manager())));
    }
    @Test void onlyManagementRolesCanAssign(){
        assertDoesNotThrow(()->policy.requireAssign(9L,user(id(1),TestRoles.manager())));
        assertDoesNotThrow(()->policy.requireAssign(9L,user(id(2),TestRoles.admin())));
        assertThrows(TicketOperationForbiddenException.class,()->policy.requireAssign(9L,user(id(3),TestRoles.user())));
    }
    @Test void assigneeCanTakeOpenTicketIntoProgress(){
        Ticket ticket=mock(Ticket.class); User creator=user(id(1),TestRoles.user()),assignee=user(id(2),TestRoles.user());
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.isAssignedTo(assignee)).thenReturn(true); when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        assertDoesNotThrow(()->policy.requireStatusChange(ticket,assignee,TicketStatus.IN_PROGRESS));
    }
    @Test void creatorAndManagementCanReopenButAssigneeCannot(){
        Ticket ticket=mock(Ticket.class); User creator=user(id(1),TestRoles.user()),assignee=user(id(2),TestRoles.user());
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getId()).thenReturn(9L);
        assertDoesNotThrow(()->policy.requireReopen(ticket,creator));
        assertDoesNotThrow(()->policy.requireReopen(ticket,user(id(3),TestRoles.manager())));
        assertThrows(TicketReopenForbiddenException.class,()->policy.requireReopen(ticket,assignee));
    }
    private User user(UUID id,Role role){User user=mock(User.class);when(user.getId()).thenReturn(id);when(user.getRole()).thenReturn(role);return user;}
}
