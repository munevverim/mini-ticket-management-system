package com.essa.ticket_management.notification.api.dto;

import com.essa.ticket_management.notification.domain.NotificationType;

public record NotificationPreferenceResponse(NotificationType type, boolean enabled, boolean mandatory) {
}
