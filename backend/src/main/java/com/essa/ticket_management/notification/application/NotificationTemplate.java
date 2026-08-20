package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.domain.NotificationType;

public interface NotificationTemplate {
    NotificationType type();

    String title(NotificationTemplateContext context);

    String message(NotificationTemplateContext context);
}
