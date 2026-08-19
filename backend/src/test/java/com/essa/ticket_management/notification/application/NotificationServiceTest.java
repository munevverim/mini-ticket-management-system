package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.infrastructure.persistence.NotificationRepository;
import com.essa.ticket_management.notification.domain.NotificationType;
import com.essa.ticket_management.outbox.infrastructure.OutboxEventRepository;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.MessageSource;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {
    @Mock NotificationRepository notifications;
    @Mock OutboxEventRepository outbox;
    @Mock ObjectMapper objectMapper;
    @Mock UserRepository users;
    @Mock MessageSource messageSource;
    @Mock NotificationPreferenceService preferenceService;
    @InjectMocks NotificationService service;

    @Test
    void marksAllUnreadNotificationsOfCurrentUserAsRead() {
        User user = mock(User.class);
        UUID userId = UUID.randomUUID();
        when(user.getId()).thenReturn(userId);
        when(notifications.markAllAsRead(eq(userId), any(Instant.class))).thenReturn(3);

        Instant before = Instant.now();
        int updatedCount = service.markAllRead(user);
        Instant after = Instant.now();

        assertEquals(3, updatedCount);
        ArgumentCaptor<Instant> readAt = ArgumentCaptor.forClass(Instant.class);
        verify(notifications).markAllAsRead(eq(userId), readAt.capture());
        assertFalse(readAt.getValue().isBefore(before));
        assertFalse(readAt.getValue().isAfter(after));
    }

    @Test
    void doesNotPersistNotificationOrOutboxWhenRecipientDisabledItsType() {
        Ticket ticket = mock(Ticket.class);
        User actor = mock(User.class);
        User recipient = mock(User.class);
        when(preferenceService.isEnabled(recipient, NotificationType.TICKET_ASSIGNED)).thenReturn(false);
        when(messageSource.getMessage(anyString(), any(), any())).thenReturn("message");

        service.ticketAssigned(ticket, actor, recipient);

        verifyNoInteractions(notifications, outbox);
    }
}
