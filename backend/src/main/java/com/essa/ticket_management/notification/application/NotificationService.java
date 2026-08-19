package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.notification.api.dto.NotificationResponse;
import com.essa.ticket_management.notification.application.event.NotificationMessage;
import com.essa.ticket_management.notification.domain.*;
import com.essa.ticket_management.notification.infrastructure.persistence.NotificationRepository;
import com.essa.ticket_management.outbox.domain.OutboxEvent;
import com.essa.ticket_management.outbox.infrastructure.OutboxEventRepository;
import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.shared.exception.UnauthorizedException;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notifications;
    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final UserRepository users;
    private final MessageSource messageSource;
    private final NotificationPreferenceService preferenceService;

    public void ticketCreated(Ticket ticket, User actor) {
        users.findAllByRoleIn(List.of(Role.MANAGER, Role.ADMIN)).stream().filter(u -> !u.getId().equals(actor.getId())).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_CREATED,
                message("notification.ticket.created.title"),
                message("notification.ticket.created.message", ticket.getId(), actor.getName())));
    }

    public void ticketAssigned(Ticket ticket, User actor, User recipient) {
        publish(ticket, actor, recipient, NotificationType.TICKET_ASSIGNED,
                message("notification.ticket.assigned.title"),
                message("notification.ticket.assigned.message", ticket.getId()));
    }

    public void ticketUpdated(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_UPDATED,
                message("notification.ticket.updated.title"),
                message("notification.ticket.updated.message", ticket.getId())));
    }

    public void ticketReopened(Ticket ticket, User actor, String reason) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_REOPENED,
                message("notification.ticket.reopened.title"),
                message("notification.ticket.reopened.message", ticket.getId(), reason)));
    }

    public void ticketDeleted(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_DELETED,
                message("notification.ticket.deleted.title"),
                message("notification.ticket.deleted.message", ticket.getId())));
    }

    public void commentAdded(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.COMMENT_ADDED,
                message("notification.comment.added.title"),
                message("notification.comment.added.message", ticket.getId(), actor.getName())));
    }

    public void subtaskAssigned(Subtask subtask, User actor, User recipient) {
        if (recipient.getId().equals(actor.getId())) return;
        publish(subtask.getTicket(), actor, recipient, NotificationType.SUBTASK_ASSIGNED,
                message("notification.subtask.assigned.title"),
                message("notification.subtask.assigned.message", subtask.getTicket().getId(), subtask.getTitle()));
    }

    public void subtaskCompleted(Subtask subtask, User actor) {
        recipients(subtask.getTicket(), actor).forEach(recipient -> publish(subtask.getTicket(), actor, recipient,
                NotificationType.SUBTASK_COMPLETED, message("notification.subtask.completed.title"),
                message("notification.subtask.completed.message", subtask.getTitle(), subtask.getTicket().getId())));
    }

    public void subtaskReopened(Subtask subtask, User actor) {
        User recipient = subtask.getAssignedTo();
        if (recipient == null || recipient.getId().equals(actor.getId())) return;
        publish(subtask.getTicket(), actor, recipient, NotificationType.SUBTASK_REOPENED,
                message("notification.subtask.reopened.title"),
                message("notification.subtask.reopened.message", subtask.getTitle(), subtask.getTicket().getId()));
    }

    public void slaAlert(Ticket ticket, NotificationType type, String title, String message) {
        Set<User> recipients = new LinkedHashSet<>();
        if (ticket.getAssignedTo() != null) recipients.add(ticket.getAssignedTo());
        recipients.addAll(users.findAllByRoleIn(List.of(Role.MANAGER, Role.ADMIN)));
        recipients.forEach(recipient -> publish(ticket, null, recipient, type, title, message));
    }

    public void resolutionSlaAlert(Ticket ticket, NotificationType type, String title, String message) {
        Set<User> recipients = new LinkedHashSet<>();
        if (ticket.getAssignedTo() != null) recipients.add(ticket.getAssignedTo());
        if (type != NotificationType.SLA_RESOLUTION_APPROACHING || ticket.getAssignedTo() == null) {
            recipients.addAll(users.findAllByRoleIn(List.of(Role.MANAGER, Role.ADMIN)));
        }
        recipients.forEach(recipient -> publish(ticket, null, recipient, type, title, message));
    }

    private Set<User> recipients(Ticket ticket, User actor) {
        Set<User> result = new LinkedHashSet<>();
        if (ticket.getCreatedBy() != null && !ticket.getCreatedBy().getId().equals(actor.getId()))
            result.add(ticket.getCreatedBy());
        if (ticket.getAssignedTo() != null && !ticket.getAssignedTo().getId().equals(actor.getId()))
            result.add(ticket.getAssignedTo());
        return result;
    }

    private String message(String key, Object... arguments) {
        return messageSource.getMessage(key, arguments, LocaleContextHolder.getLocale());
    }

    private void publish(Ticket ticket, User actor, User recipient, NotificationType type, String title, String message) {
        if (!preferenceService.isEnabled(recipient, type)) {
            log.debug("Notification skipped by user preference. type={}, recipientId={}", type, recipient.getId());
            return;
        }
        Notification n = notifications.save(new Notification(recipient, actor, ticket, type, title, message));
        NotificationMessage event = new NotificationMessage(recipient.getId(), toResponse(n));
        OutboxEvent outboxEvent = outbox.save(new OutboxEvent("NOTIFICATION", n.getId(), type.name(), objectMapper.writeValueAsString(event)));
        log.debug("Notification and outbox event persisted. notificationId={}, eventId={}, type={}, ticketId={}, recipientId={}, actorId={}", n.getId(), outboxEvent.getId(), type, ticket.getId(), recipient.getId(), actor == null ? null : actor.getId());
    }

    @Transactional(readOnly = true)
    public PageResponse<NotificationResponse> list(User user, Pageable pageable) {
        return PageResponse.from(notifications.findByRecipientIdOrderByCreatedAtDesc(user.getId(), pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public long unread(User user) {
        return notifications.countByRecipientIdAndReadAtIsNull(user.getId());
    }

    @Transactional
    public NotificationResponse markRead(Long id, User user) {
        Notification n = notifications.findById(id).filter(x -> x.getRecipient().getId().equals(user.getId())).orElseThrow(() -> {
            log.warn("Notification access denied. notificationId={}, userId={}", id, user.getId());
            return new UnauthorizedException();
        });
        n.markRead();
        log.debug("Notification marked as read. notificationId={}, userId={}", id, user.getId());
        return toResponse(n);
    }

    @Transactional
    public int markAllRead(User user) {
        int updatedCount = notifications.markAllAsRead(user.getId(), Instant.now());
        log.debug("All notifications marked as read. userId={}, updatedCount={}", user.getId(), updatedCount);
        return updatedCount;
    }

    public NotificationResponse toResponse(Notification n) {
        User actor = n.getActor();
        return new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.getTicket() == null ? null : n.getTicket().getId(), actor == null ? null : actor.getId(), actor == null ? "Sistem" : actor.getName() + " " + actor.getSurname(), n.getReadAt() != null, n.getCreatedAt());
    }
}
