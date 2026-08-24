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
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
    private final NotificationPreferenceService preferenceService;
    private final NotificationTemplateRegistry templates;
    private final EntityManager entityManager;

    public void ticketCreated(Ticket ticket, User actor) {
        NotificationTemplateContext context = NotificationTemplateContext.ticket(ticket, actor);
        users.findAllByRolePermission(Permission.TICKET_VIEW_ANY).stream().filter(u -> !u.getId().equals(actor.getId()))
                .forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_CREATED, context));
    }

    public void ticketAssigned(Ticket ticket, User actor, User recipient) {
        publish(ticket, actor, recipient, NotificationType.TICKET_ASSIGNED,
                NotificationTemplateContext.ticket(ticket, actor));
    }

    public void ticketUpdated(Ticket ticket, User actor) {
        NotificationTemplateContext context = NotificationTemplateContext.ticket(ticket, actor);
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_UPDATED, context));
    }

    public void ticketReopened(Ticket ticket, User actor, String reason) {
        NotificationTemplateContext context = NotificationTemplateContext.ticketReopened(ticket, actor, reason);
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_REOPENED, context));
    }

    public void ticketDeleted(Ticket ticket, User actor) {
        NotificationTemplateContext context = NotificationTemplateContext.ticket(ticket, actor);
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_DELETED, context));
    }

    public void commentAdded(Ticket ticket, User actor) {
        NotificationTemplateContext context = NotificationTemplateContext.ticket(ticket, actor);
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.COMMENT_ADDED, context));
    }

    public void subtaskAssigned(Subtask subtask, User actor, User recipient) {
        if (recipient.getId().equals(actor.getId())) return;
        publish(subtask.getTicket(), actor, recipient, NotificationType.SUBTASK_ASSIGNED,
                NotificationTemplateContext.subtask(subtask, actor));
    }

    public void subtaskCompleted(Subtask subtask, User actor) {
        NotificationTemplateContext context = NotificationTemplateContext.subtask(subtask, actor);
        recipients(subtask.getTicket(), actor).forEach(recipient -> publish(subtask.getTicket(), actor, recipient,
                NotificationType.SUBTASK_COMPLETED, context));
    }

    public void subtaskReopened(Subtask subtask, User actor) {
        User recipient = subtask.getAssignedTo();
        if (recipient == null || recipient.getId().equals(actor.getId())) return;
        publish(subtask.getTicket(), actor, recipient, NotificationType.SUBTASK_REOPENED,
                NotificationTemplateContext.subtask(subtask, actor));
    }

    public void slaAlert(Ticket ticket, NotificationType type, String title, String message) {
        Set<User> recipients = new LinkedHashSet<>(ticket.getAssignees());
        recipients.addAll(users.findAllByRolePermission(Permission.TICKET_VIEW_ANY));
        recipients.forEach(recipient -> publish(ticket, null, recipient, type, title, message));
    }

    public void resolutionSlaAlert(Ticket ticket, NotificationType type, String title, String message) {
        Set<User> recipients = new LinkedHashSet<>(ticket.getAssignees());
        if (type != NotificationType.SLA_RESOLUTION_APPROACHING || ticket.getAssignees().isEmpty()) {
            recipients.addAll(users.findAllByRolePermission(Permission.TICKET_VIEW_ANY));
        }
        recipients.forEach(recipient -> publish(ticket, null, recipient, type, title, message));
    }

    public void automationAlert(Ticket ticket, User recipient, String title, String message) {
        publish(ticket, null, recipient, NotificationType.AUTOMATION_ALERT, title, message);
    }

    private Set<User> recipients(Ticket ticket, User actor) {
        Set<User> result = new LinkedHashSet<>();
        if (ticket.getCreatedBy() != null && !ticket.getCreatedBy().getId().equals(actor.getId()))
            result.add(ticket.getCreatedBy());
        ticket.getAssignees().stream()
                .filter(assignee -> !assignee.getId().equals(actor.getId()))
                .forEach(result::add);
        return result;
    }

    private void publish(Ticket ticket, User actor, User recipient, NotificationType type, NotificationTemplateContext context) {
        if (!preferenceService.isEnabled(recipient, type)) {
            log.debug("Notification skipped by user preference. type={}, recipientId={}", type, recipient.getId());
            return;
        }
        NotificationTemplate template = templates.require(type);
        persist(ticket, actor, recipient, type, template.title(context), template.message(context));
    }

    private void publish(Ticket ticket, User actor, User recipient, NotificationType type, String title, String message) {
        if (!preferenceService.isEnabled(recipient, type)) {
            log.debug("Notification skipped by user preference. type={}, recipientId={}", type, recipient.getId());
            return;
        }
        persist(ticket, actor, recipient, type, title, message);
    }

    private void persist(Ticket ticket, User actor, User recipient, NotificationType type, String title, String message) {
        Notification n = notifications.save(new Notification(recipient, actor, ticket, type, title, message));
        NotificationMessage event = new NotificationMessage(recipient.getId(), toResponse(n));
        OutboxEvent outboxEvent = outbox.save(new OutboxEvent("NOTIFICATION", n.getId(), type.name(), objectMapper.writeValueAsString(event)));
        log.debug("Notification and outbox event persisted. notificationId={}, eventId={}, type={}, ticketId={}, recipientId={}, actorId={}", n.getId(), outboxEvent.getId(), type, ticket.getId(), recipient.getId(), actor == null ? null : actor.getId());
        // See TicketHistoryService.record() for why: keeping this managed would let a same-transaction
        // ticket deletion later trip Hibernate's checkForTransientReferences on n.ticket.
        entityManager.detach(n);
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
