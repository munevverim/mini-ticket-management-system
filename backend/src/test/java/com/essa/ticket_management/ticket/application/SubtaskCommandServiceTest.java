package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.CreateSubtaskRequest;
import com.essa.ticket_management.ticket.api.dto.SubtaskResponse;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.SubtaskMapper;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;
import java.time.Clock;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SubtaskCommandServiceTest {
    @Mock TicketRepository tickets;
    @Mock SubtaskRepository subtasks;
    @Mock UserRepository users;
    @Mock CurrentUserProvider currentUserProvider;
    @Mock SubtaskAccessPolicy accessPolicy;
    @Mock SubtaskMapper mapper;
    @Mock SubtaskHistoryService historyService;
    @Mock com.essa.ticket_management.notification.application.NotificationService notificationService;
    @Mock Clock clock;

    private SubtaskCommandService service;

    @BeforeEach
    void setUp() {
        service = new SubtaskCommandService(tickets, subtasks, users, currentUserProvider, accessPolicy, mapper,
                historyService, notificationService, clock);
    }

    @Test
    void createsSubtaskWithTicketAssigneeWhenRequestHasNoAssignee() {
        Ticket ticket = mock(Ticket.class);
        User actor = mock(User.class);
        User ticketAssignee = mock(User.class);
        SubtaskResponse response = mock(SubtaskResponse.class);
        when(tickets.findDetailedByIdForUpdate(42L)).thenReturn(Optional.of(ticket));
        when(currentUserProvider.get()).thenReturn(actor);
        when(ticket.getAssignedTo()).thenReturn(ticketAssignee);
        when(subtasks.save(any(Subtask.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.toResponse(any(Subtask.class))).thenReturn(response);

        SubtaskResponse result = service.create(42L,
                new CreateSubtaskRequest("  Kurulum yap  ", "  Kurumsal ayarları uygula  ", null));

        ArgumentCaptor<Subtask> captor = ArgumentCaptor.forClass(Subtask.class);
        verify(subtasks).save(captor.capture());
        Subtask saved = captor.getValue();
        assertEquals("Kurulum yap", saved.getTitle());
        assertEquals("Kurumsal ayarları uygula", saved.getDescription());
        assertSame(ticketAssignee, saved.getAssignedTo());
        assertSame(actor, saved.getCreatedBy());
        assertSame(response, result);
        verify(accessPolicy).requireCreate(ticket, actor);
        verify(ticket).ensureEditable();
        verify(accessPolicy, never()).requireAssign(anyLong(), any());
    }

    @Test
    void managementMaySelectDifferentAssignee() {
        UUID assigneeId = UUID.randomUUID();
        Ticket ticket = mock(Ticket.class);
        User actor = mock(User.class);
        User selectedAssignee = mock(User.class);
        when(tickets.findDetailedByIdForUpdate(42L)).thenReturn(Optional.of(ticket));
        when(currentUserProvider.get()).thenReturn(actor);
        when(ticket.getId()).thenReturn(42L);
        when(users.findById(assigneeId)).thenReturn(Optional.of(selectedAssignee));
        when(subtasks.save(any(Subtask.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(42L, new CreateSubtaskRequest("Kurulum", null, assigneeId));

        ArgumentCaptor<Subtask> captor = ArgumentCaptor.forClass(Subtask.class);
        verify(subtasks).save(captor.capture());
        assertSame(selectedAssignee, captor.getValue().getAssignedTo());
        verify(accessPolicy).requireAssign(42L, actor);
    }
}
