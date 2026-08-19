package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.api.dto.*;
import com.essa.ticket_management.notification.application.exception.InvalidNotificationPreferenceException;
import com.essa.ticket_management.notification.domain.*;
import com.essa.ticket_management.notification.infrastructure.persistence.NotificationPreferenceRepository;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationPreferenceService {
    private static final Set<NotificationType> MANDATORY_TYPES = EnumSet.of(
            NotificationType.SLA_BREACHED,
            NotificationType.SLA_RESOLUTION_CRITICAL,
            NotificationType.SLA_RESOLUTION_BREACHED
    );

    private final NotificationPreferenceRepository preferences;

    @Transactional(readOnly = true)
    public List<NotificationPreferenceResponse> list(User user) {
        Map<NotificationType, NotificationPreference> existing = preferences.findAllByUserId(user.getId()).stream()
                .collect(Collectors.toMap(NotificationPreference::getType, Function.identity()));
        return Arrays.stream(NotificationType.values())
                .map(type -> response(type, existing.get(type)))
                .toList();
    }

    @Transactional
    public List<NotificationPreferenceResponse> update(User user, UpdateNotificationPreferencesRequest request) {
        Map<NotificationType, NotificationPreference> existing = preferences.findAllByUserId(user.getId()).stream()
                .collect(Collectors.toMap(NotificationPreference::getType, Function.identity()));
        Set<NotificationType> requestedTypes = EnumSet.noneOf(NotificationType.class);

        for (UpdateNotificationPreferenceRequest item : request.preferences()) {
            if (!requestedTypes.add(item.type()) || isMandatory(item.type()) && !item.enabled()) {
                throw new InvalidNotificationPreferenceException(item.type());
            }
            NotificationPreference preference = existing.computeIfAbsent(item.type(),
                    type -> new NotificationPreference(user, type, item.enabled()));
            preference.changeEnabled(item.enabled());
        }

        preferences.saveAll(existing.values());
        return Arrays.stream(NotificationType.values())
                .map(type -> response(type, existing.get(type)))
                .toList();
    }

    @Transactional(readOnly = true)
    public boolean isEnabled(User user, NotificationType type) {
        if (isMandatory(type)) return true;
        return preferences.findByUserIdAndType(user.getId(), type)
                .map(NotificationPreference::isEnabled)
                .orElse(true);
    }

    private NotificationPreferenceResponse response(NotificationType type, NotificationPreference preference) {
        return new NotificationPreferenceResponse(type,
                isMandatory(type) || preference == null || preference.isEnabled(), isMandatory(type));
    }

    private boolean isMandatory(NotificationType type) {
        return MANDATORY_TYPES.contains(type);
    }
}
