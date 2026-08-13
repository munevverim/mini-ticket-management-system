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
    @Mock TicketMapper mapper; @InjectMocks TicketCommandService service;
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
        when(manager.getRole()).thenReturn(Role.MANAGER); when(tickets.findDetailedById(7L)).thenReturn(Optional.of(ticket));
        when(current.get()).thenReturn(manager); when(users.findById(3L)).thenReturn(Optional.of(assignee));
        service.assign(7L,new AssignTicketRequest(3L)); verify(ticket).assignTo(assignee);
    }
}
