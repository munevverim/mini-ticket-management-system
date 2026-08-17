package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.sla.application.SlaTrackingService;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;

@ExtendWith(MockitoExtension.class)
class TicketCommandServiceTest {
    @Mock TicketRepository tickets; @Mock UserRepository users; @Mock CurrentUserProvider current;
    @Mock TicketMapper mapper; @Mock com.essa.ticket_management.notification.application.NotificationService notificationService;
    @Mock SlaTrackingService slaTrackingService; @Mock TicketCatalogService catalogService;
    @Mock TicketHistoryService historyService; @InjectMocks TicketCommandService service;
    @Test void managerCanCreateAndAssignTicketAtomically(){
        User manager=mock(User.class), assignee=mock(User.class);
        when(manager.getRole()).thenReturn(Role.MANAGER); when(manager.getId()).thenReturn(id(1));
        when(assignee.getId()).thenReturn(id(3)); when(current.get()).thenReturn(manager);
        when(users.findById(id(3))).thenReturn(Optional.of(assignee));
        TicketCategory category=mock(TicketCategory.class); TicketSubcategory subcategory=mock(TicketSubcategory.class);
        when(catalogService.requireActiveSelection(1L,11L)).thenReturn(new TicketCatalogService.Selection(category,subcategory));
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation->invocation.getArgument(0));

        service.create(new CreateTicketRequest("Title","Description",TicketPriority.HIGH,1L,11L,id(3)));

        ArgumentCaptor<Ticket> ticket=ArgumentCaptor.forClass(Ticket.class); verify(tickets).save(ticket.capture());
        verify(slaTrackingService).start(ticket.getValue());
        assertSame(assignee,ticket.getValue().getAssignedTo());
        verify(notificationService).ticketCreated(ticket.getValue(),manager);
        verify(notificationService).ticketAssigned(ticket.getValue(),manager,assignee);
    }
    @Test void userCannotAssignWhileCreatingTicket(){
        User actor=mock(User.class); when(actor.getRole()).thenReturn(Role.USER); when(actor.getId()).thenReturn(id(2)); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.create(new CreateTicketRequest("Title","Description",TicketPriority.LOW,1L,11L,id(3))));
        verifyNoInteractions(tickets,notificationService);
    }
    @Test void userCannotUpdateAnotherUsersTicket(){
        User owner=mock(User.class), actor=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner); when(ticket.getId()).thenReturn(9L);
        when(owner.getId()).thenReturn(id(1)); when(actor.getId()).thenReturn(id(2)); when(actor.getRole()).thenReturn(Role.USER);
        when(tickets.findDetailedById(9L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.update(9L,new UpdateTicketRequest("T","D",TicketPriority.LOW,1L,11L)));
        verify(ticket,never()).update(any(),any(),any(),any(),any());
    }
    @Test void managerCanAssignTicket(){
        User manager=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(manager.getRole()).thenReturn(Role.MANAGER); when(tickets.findDetailedByIdForUpdate(7L)).thenReturn(Optional.of(ticket));
        when(current.get()).thenReturn(manager); when(users.findById(id(3))).thenReturn(Optional.of(assignee));
        service.assign(7L,new AssignTicketRequest(id(3))); verify(ticket).assignTo(assignee);
    }
    @Test void changeStatusLoadsTicketWithWriteLock(){
        User owner=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(owner.getId()).thenReturn(id(1)); when(owner.getRole()).thenReturn(Role.MANAGER);
        when(tickets.findDetailedByIdForUpdate(5L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(owner);

        service.changeStatus(5L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(tickets).findDetailedByIdForUpdate(5L);
        verify(tickets,never()).findDetailedById(5L);
        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
        verify(slaTrackingService).recordStatusTransition(ticket,TicketStatus.IN_PROGRESS,owner);
    }
    @Test void assignedUserCanTakeTicketIntoProgress(){
        User creator=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getAssignedTo()).thenReturn(assignee);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(creator.getId()).thenReturn(id(1)); when(assignee.getId()).thenReturn(id(2)); when(assignee.getRole()).thenReturn(Role.USER);
        when(tickets.findDetailedByIdForUpdate(8L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(assignee);

        service.changeStatus(8L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
        verify(slaTrackingService).recordStatusTransition(ticket,TicketStatus.IN_PROGRESS,assignee);
    }
}
