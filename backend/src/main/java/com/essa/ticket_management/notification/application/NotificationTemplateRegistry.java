package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.domain.NotificationType;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.Map;

@Component
public class NotificationTemplateRegistry {
    private final Map<NotificationType, NotificationTemplate> templates = new EnumMap<>(NotificationType.class);

    public NotificationTemplateRegistry(MessageSource messageSource) {
        register(new MessageSourceNotificationTemplate(NotificationType.TICKET_CREATED,
                "notification.ticket.created.title", "notification.ticket.created.message",
                context -> new Object[]{context.ticket().getId(), context.actor().getName()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.TICKET_ASSIGNED,
                "notification.ticket.assigned.title", "notification.ticket.assigned.message",
                context -> new Object[]{context.ticket().getId()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.TICKET_UPDATED,
                "notification.ticket.updated.title", "notification.ticket.updated.message",
                context -> new Object[]{context.ticket().getId()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.TICKET_REOPENED,
                "notification.ticket.reopened.title", "notification.ticket.reopened.message",
                context -> new Object[]{context.ticket().getId(), context.reason()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.TICKET_DELETED,
                "notification.ticket.deleted.title", "notification.ticket.deleted.message",
                context -> new Object[]{context.ticket().getId()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.COMMENT_ADDED,
                "notification.comment.added.title", "notification.comment.added.message",
                context -> new Object[]{context.ticket().getId(), context.actor().getName()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.SUBTASK_ASSIGNED,
                "notification.subtask.assigned.title", "notification.subtask.assigned.message",
                context -> new Object[]{context.ticket().getId(), context.subtask().getTitle()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.SUBTASK_COMPLETED,
                "notification.subtask.completed.title", "notification.subtask.completed.message",
                context -> new Object[]{context.subtask().getTitle(), context.ticket().getId()}, messageSource));
        register(new MessageSourceNotificationTemplate(NotificationType.SUBTASK_REOPENED,
                "notification.subtask.reopened.title", "notification.subtask.reopened.message",
                context -> new Object[]{context.subtask().getTitle(), context.ticket().getId()}, messageSource));
    }

    public NotificationTemplate require(NotificationType type) {
        NotificationTemplate template = templates.get(type);
        if (template == null) {
            throw new IllegalArgumentException("Notification template not registered: " + type);
        }
        return template;
    }

    private void register(NotificationTemplate template) {
        templates.put(template.type(), template);
    }
}
