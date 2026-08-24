package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.sla.application.SlaTrackingService;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import com.essa.ticket_management.TestRoles;
import static com.essa.ticket_management.TestIds.id;

@ExtendWith(MockitoExtension.class)
class TicketCommandServiceTest {
    @Mock TicketRepository tickets; @Mock UserRepository users; @Mock CurrentUserProvider current;
    @Mock TicketMapper mapper; @Mock com.essa.ticket_management.notification.application.NotificationService notificationService;
    @Mock SlaTrackingService slaTrackingService; @Mock TicketCatalogService catalogService;
    @Mock TicketHistoryService historyService; @Spy TicketAccessPolicy accessPolicy=new TicketAccessPolicy();
    @Mock TicketAssignmentHistoryService assignmentHistoryService;
    @Mock SubtaskRepository subtasks;
    @Mock com.essa.ticket_management.automation.application.AutomationEventRecorder automationEvents;
    @InjectMocks TicketCommandService service;
    @Test void managerCanCreateAndAssignTicketAtomically(){
        User manager=mock(User.class), assignee=mock(User.class);
        when(manager.getRole()).thenReturn(TestRoles.manager()); when(manager.getId()).thenReturn(id(1));
        when(assignee.getId()).thenReturn(id(3)); when(current.get()).thenReturn(manager);
        when(users.findById(id(3))).thenReturn(Optional.of(assignee));
        TicketCategory category=mock(TicketCategory.class); TicketSubcategory subcategory=mock(TicketSubcategory.class);
        when(catalogService.requireActiveSelection(1L,11L)).thenReturn(new TicketCatalogService.Selection(category,subcategory));
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation->invocation.getArgument(0));

        service.create(new CreateTicketRequest("Title","Description",TicketPriority.HIGH,1L,11L,Set.of(id(3))));

        ArgumentCaptor<Ticket> ticket=ArgumentCaptor.forClass(Ticket.class); verify(tickets).save(ticket.capture());
        verify(slaTrackingService).start(ticket.getValue());
        assertTrue(ticket.getValue().getAssignees().contains(assignee));
        verify(notificationService).ticketCreated(ticket.getValue(),manager);
        verify(notificationService).ticketAssigned(ticket.getValue(),manager,assignee);
    }
    @Test void managerCanCreateTicketWithMultipleAssigneesAndNotifyEachOne(){
        User manager=mock(User.class), firstAssignee=mock(User.class), secondAssignee=mock(User.class);
        when(manager.getRole()).thenReturn(TestRoles.manager()); when(manager.getId()).thenReturn(id(1));
        when(firstAssignee.getId()).thenReturn(id(3)); when(secondAssignee.getId()).thenReturn(id(4));
        when(current.get()).thenReturn(manager);
        when(users.findById(id(3))).thenReturn(Optional.of(firstAssignee));
        when(users.findById(id(4))).thenReturn(Optional.of(secondAssignee));
        TicketCategory category=mock(TicketCategory.class); TicketSubcategory subcategory=mock(TicketSubcategory.class);
        when(catalogService.requireActiveSelection(1L,11L)).thenReturn(new TicketCatalogService.Selection(category,subcategory));
        when(tickets.save(any(Ticket.class))).thenAnswer(invocation->invocation.getArgument(0));

        service.create(new CreateTicketRequest("Title","Description",TicketPriority.HIGH,1L,11L,Set.of(id(3),id(4))));

        ArgumentCaptor<Ticket> ticket=ArgumentCaptor.forClass(Ticket.class); verify(tickets).save(ticket.capture());
        assertTrue(ticket.getValue().getAssignees().containsAll(Set.of(firstAssignee,secondAssignee)));
        verify(notificationService).ticketAssigned(ticket.getValue(),manager,firstAssignee);
        verify(notificationService).ticketAssigned(ticket.getValue(),manager,secondAssignee);
    }
    @Test void userCannotAssignWhileCreatingTicket(){
        User actor=mock(User.class); when(actor.getRole()).thenReturn(TestRoles.user()); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.create(new CreateTicketRequest("Title","Description",TicketPriority.LOW,1L,11L,Set.of(id(3)))));
        verifyNoInteractions(tickets,notificationService);
    }
    @Test void userCannotUpdateAnotherUsersTicket(){
        User owner=mock(User.class), actor=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner); when(ticket.getId()).thenReturn(9L);
        when(owner.getId()).thenReturn(id(1)); when(actor.getId()).thenReturn(id(2)); when(actor.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedById(9L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(actor);
        assertThrows(TicketOperationForbiddenException.class,()->service.update(9L,new UpdateTicketRequest("T","D",TicketPriority.LOW,1L,11L)));
        verify(ticket,never()).update(any(),any(),any(),any(),any());
    }
    @Test void managerCanAssignTicket(){
        User manager=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(manager.getRole()).thenReturn(TestRoles.manager()); when(tickets.findDetailedByIdForUpdate(7L)).thenReturn(Optional.of(ticket));
        when(current.get()).thenReturn(manager); when(users.findById(id(3))).thenReturn(Optional.of(assignee));
        when(ticket.getAssignees()).thenReturn(Set.of());
        service.assign(7L,new AssignTicketRequest(Set.of(id(3)))); verify(ticket).reassign(Set.of(assignee));
    }
    @Test void managerAssigningMultipleUsersNotifiesOnlyNewAssignees(){
        User manager=mock(User.class), existingAssignee=mock(User.class), newAssignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(manager.getRole()).thenReturn(TestRoles.manager()); when(manager.getId()).thenReturn(id(1));
        when(existingAssignee.getId()).thenReturn(id(3)); when(newAssignee.getId()).thenReturn(id(4));
        when(tickets.findDetailedByIdForUpdate(7L)).thenReturn(Optional.of(ticket));
        when(current.get()).thenReturn(manager);
        when(users.findById(id(3))).thenReturn(Optional.of(existingAssignee));
        when(users.findById(id(4))).thenReturn(Optional.of(newAssignee));
        when(ticket.getAssignees()).thenReturn(Set.of(existingAssignee));

        service.assign(7L,new AssignTicketRequest(Set.of(id(3),id(4))));

        verify(ticket).reassign(Set.of(existingAssignee,newAssignee));
        verify(notificationService,never()).ticketAssigned(ticket,manager,existingAssignee);
        verify(notificationService).ticketAssigned(ticket,manager,newAssignee);
    }
    @Test void changeStatusLoadsTicketWithWriteLock(){
        User owner=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(owner);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(owner.getId()).thenReturn(id(1)); when(owner.getRole()).thenReturn(TestRoles.manager());
        when(tickets.findDetailedByIdForUpdate(5L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(owner);

        service.changeStatus(5L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(tickets).findDetailedByIdForUpdate(5L);
        verify(tickets,never()).findDetailedById(5L);
        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
        verify(slaTrackingService).recordStatusTransition(ticket,TicketStatus.IN_PROGRESS,owner);
    }
    @Test void assignedUserCanTakeTicketIntoProgress(){
        User creator=mock(User.class), assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.isAssignedTo(assignee)).thenReturn(true);
        when(ticket.getStatus()).thenReturn(TicketStatus.OPEN);
        when(creator.getId()).thenReturn(id(1)); when(assignee.getId()).thenReturn(id(2)); when(assignee.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedByIdForUpdate(8L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(assignee);

        service.changeStatus(8L,new ChangeTicketStatusRequest(TicketStatus.IN_PROGRESS));

        verify(ticket).changeStatus(TicketStatus.IN_PROGRESS);
        verify(slaTrackingService).recordStatusTransition(ticket,TicketStatus.IN_PROGRESS,assignee);
    }
    @Test void ticketWithIncompleteSubtasksCannotBeClosed(){
        User creator=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(creator);
        when(ticket.getStatus()).thenReturn(TicketStatus.RESOLVED);
        when(creator.getId()).thenReturn(id(1)); when(creator.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedByIdForUpdate(15L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(creator);
        when(subtasks.existsByTicketIdAndStatusIn(eq(15L), anyCollection())).thenReturn(true);

        assertThrows(com.essa.ticket_management.ticket.application.exception.TicketHasIncompleteSubtasksException.class,
                () -> service.changeStatus(15L, new ChangeTicketStatusRequest(TicketStatus.CLOSED)));

        verify(ticket, never()).changeStatus(any());
        verifyNoInteractions(slaTrackingService, historyService, notificationService);
    }
    @Test void ticketWithIncompleteSubtasksCannotBeResolved(){
        User assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.isAssignedTo(assignee)).thenReturn(true);
        when(ticket.getStatus()).thenReturn(TicketStatus.IN_PROGRESS);
        when(assignee.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedByIdForUpdate(16L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(assignee);
        when(subtasks.existsByTicketIdAndStatusIn(eq(16L), anyCollection())).thenReturn(true);

        assertThrows(com.essa.ticket_management.ticket.application.exception.TicketHasIncompleteSubtasksException.class,
                () -> service.changeStatus(16L, new ChangeTicketStatusRequest(TicketStatus.RESOLVED)));

        verify(ticket, never()).changeStatus(any());
        verifyNoInteractions(slaTrackingService, historyService, notificationService);
    }
    @Test void creatorCanReopenTicketWithWriteLockAndTrimmedReason(){
        User creator=mock(User.class); Ticket ticket=mock(Ticket.class); TicketResponse response=mock(TicketResponse.class);
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getId()).thenReturn(12L);
        when(creator.getId()).thenReturn(id(1)); when(creator.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedByIdForUpdate(12L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(creator);
        when(mapper.toResponse(ticket)).thenReturn(response);

        TicketResponse result=service.reopen(12L,new ReopenTicketRequest("  Sorun devam ediyor  "));

        assertSame(response,result);
        verify(tickets).findDetailedByIdForUpdate(12L);
        verify(tickets,never()).findDetailedById(12L);
        verify(accessPolicy).requireReopen(ticket,creator);
        verify(ticket).reopen();
        verify(slaTrackingService).recordReopen(ticket,creator);
        verify(historyService).recordReopen(ticket,creator,"Sorun devam ediyor");
        verify(notificationService).ticketReopened(ticket,creator,"Sorun devam ediyor");
    }
    @Test void unauthorizedReopenDoesNotChangeTicketOrCreateSideEffects(){
        User creator=mock(User.class),assignee=mock(User.class); Ticket ticket=mock(Ticket.class);
        when(ticket.getCreatedBy()).thenReturn(creator); when(ticket.getId()).thenReturn(12L);
        when(creator.getId()).thenReturn(id(1)); when(assignee.getId()).thenReturn(id(2)); when(assignee.getRole()).thenReturn(TestRoles.user());
        when(tickets.findDetailedByIdForUpdate(12L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(assignee);

        assertThrows(com.essa.ticket_management.ticket.application.exception.TicketReopenForbiddenException.class,
                ()->service.reopen(12L,new ReopenTicketRequest("Sorun devam ediyor")));

        verify(ticket,never()).reopen();
        verifyNoInteractions(slaTrackingService,historyService,notificationService);
    }
}
