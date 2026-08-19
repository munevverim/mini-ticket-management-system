package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.api.dto.*;
import com.essa.ticket_management.notification.application.exception.InvalidNotificationPreferenceException;
import com.essa.ticket_management.notification.domain.*;
import com.essa.ticket_management.notification.infrastructure.persistence.NotificationPreferenceRepository;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationPreferenceServiceTest {
    @Mock NotificationPreferenceRepository preferences;
    @InjectMocks NotificationPreferenceService service;

    @Test
    void missingPreferencesAreEnabledByDefault() {
        User user = mock(User.class);
        when(preferences.findAllByUserId(user.getId())).thenReturn(List.of());

        List<NotificationPreferenceResponse> result = service.list(user);

        assertEquals(NotificationType.values().length, result.size());
        assertTrue(result.stream().allMatch(NotificationPreferenceResponse::enabled));
    }

    @Test
    void updatesRequestedPreference() {
        User user = mock(User.class);
        when(preferences.findAllByUserId(user.getId())).thenReturn(List.of());
        var request = new UpdateNotificationPreferencesRequest(List.of(
                new UpdateNotificationPreferenceRequest(NotificationType.COMMENT_ADDED, false)));

        List<NotificationPreferenceResponse> result = service.update(user, request);

        ArgumentCaptor<Collection<NotificationPreference>> saved = collectionCaptor();
        verify(preferences).saveAll(saved.capture());
        NotificationPreference preference = saved.getValue().iterator().next();
        assertEquals(NotificationType.COMMENT_ADDED, preference.getType());
        assertFalse(preference.isEnabled());
        assertFalse(result.stream().filter(item -> item.type() == NotificationType.COMMENT_ADDED)
                .findFirst().orElseThrow().enabled());
    }

    @Test
    void mandatoryPreferenceCannotBeDisabled() {
        User user = mock(User.class);
        when(preferences.findAllByUserId(user.getId())).thenReturn(List.of());
        var request = new UpdateNotificationPreferencesRequest(List.of(
                new UpdateNotificationPreferenceRequest(NotificationType.SLA_BREACHED, false)));

        assertThrows(InvalidNotificationPreferenceException.class, () -> service.update(user, request));
        verify(preferences, never()).saveAll(any());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private ArgumentCaptor<Collection<NotificationPreference>> collectionCaptor() {
        return ArgumentCaptor.forClass((Class) Collection.class);
    }
}
