package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketCommandServiceTest {
    @Mock TicketRepository tickets; @Mock UserRepository users; @Mock CurrentUserProvider current;
    @Mock TicketMapper mapper; @Mock com.essa.ticket_management.notification.application.NotificationService notificationService; @InjectMocks TicketCommandService service;
    @Test void managerCanCreateAndAssignTicketAtomically(){
        User manager=mock(User.class), assignee=mock(User.class);
        when(manager.getRole()).thenReturn(Role.MANAGER); when(manager.getId()).thenReturn(1L);
        when(assignee.getId()).thenReturn(3L); when(current.get()).thenReturn(manager);
        when(users.findById(3L)).thenReturn(Optional.of(assignee));
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation->invocation.getArgument(0));

        service.create(new CreateTicketRequest("Title","Description",TicketPriority.HIGH,3L));

        ArgumentCaptor<Ticket> ticket=ArgumentCaptor.forClass(Ticket.class); verify(tickets).save(ticket.capture());
        assertSame(assignee,ticket.getValue().getAssignedTo());
        verify(notificationService).ticketCreated(ticket.getValue(),manager);
        verify(notificationService).ticketAssigned(ticket.getValue(),manager,assignee);
    }
    @Test void userCannotAssignWhileCreatingTicket(){
        User actor=mock(User.class); when(actor.getRole()).thenReturn(Role.USER); when(actor.getId()).thenReturn(2L); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.create(new CreateTicketRequest("Title","Description",TicketPriority.LOW,3L)));
        verifyNoInteractions(tickets,notificationService);
    }
    @Test void userCannotUpdateAnotherUsersTicket(){
        User owner=mock(User.class), actor=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner); when(ticket.getId()).thenReturn(9L);
        when(owner.getId()).thenReturn(1L); when(actor.getId()).thenReturn(2L); when(actor.getRole()).thenReturn(Role.USER);
        when(tickets.findDetailedById(9L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.update(9L,new UpdateTicketRequest("T","D",TicketPriority.LOW)));
        verify(ticket,never()).update(any(),any(),any());
    }
    @Test void managerCanAssignTicket(){
        User manager=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(manager.getRole()).thenReturn(Role.MANAGER); when(tickets.findDetailedByIdForUpdate(7L)).thenReturn(Optional.of(ticket));
        when(current.get()).thenReturn(manager); when(users.findById(3L)).thenReturn(Optional.of(assignee));
        service.assign(7L,new AssignTicketRequest(3L)); verify(ticket).assignTo(assignee);
    }
    @Test void changeStatusLoadsTicketWithWriteLock(){
        User owner=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(owner.getId()).thenReturn(1L); when(owner.getRole()).thenReturn(Role.MANAGER);
        when(tickets.findDetailedByIdForUpdate(5L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(owner);

        service.changeStatus(5L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(tickets).findDetailedByIdForUpdate(5L);
        verify(tickets,never()).findDetailedById(5L);
        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
    }
    @Test void assignedUserCanTakeTicketIntoProgress(){
        User creator=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getAssignedTo()).thenReturn(assignee);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(creator.getId()).thenReturn(1L); when(assignee.getId()).thenReturn(2L); when(assignee.getRole()).thenReturn(Role.USER);
        when(tickets.findDetailedByIdForUpdate(8L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(assignee);

        service.changeStatus(8L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
    }
}
