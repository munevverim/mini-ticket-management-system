package com.essa.ticket_management.notification.api.dto;

import com.essa.ticket_management.notification.domain.NotificationType;
import jakarta.validation.constraints.NotNull;

public record UpdateNotificationPreferenceRequest(@NotNull NotificationType type, boolean enabled) {
}
