package com.essa.ticket_management.notification.application.event;

import com.essa.ticket_management.notification.api.dto.NotificationResponse;

import java.util.UUID;

public record NotificationMessage(UUID recipientId, NotificationResponse notification) {
}
