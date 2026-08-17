package com.essa.ticket_management.notification.api.dto;

import com.essa.ticket_management.notification.domain.NotificationType;

import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(Long id, NotificationType type, String title, String message, Long ticketId,
                                   UUID actorId, String actorName, boolean read, Instant createdAt) {
}
