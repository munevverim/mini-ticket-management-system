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
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.*;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notifications;
    private final OutboxEventRepository outbox;
    private final ObjectMapper objectMapper;
    private final UserRepository users;

    public void ticketCreated(Ticket ticket, User actor) {
        users.findAllByRoleIn(List.of(Role.MANAGER, Role.ADMIN)).stream().filter(u -> !u.getId().equals(actor.getId())).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_CREATED, "Yeni ticket oluşturuldu", "TAL-" + ticket.getId() + " numaralı ticket " + actor.getName() + " tarafından oluşturuldu."));
    }

    public void ticketAssigned(Ticket ticket, User actor, User recipient) {
        publish(ticket, actor, recipient, NotificationType.TICKET_ASSIGNED, "Yeni ticket atandı", "TAL-" + ticket.getId() + " numaralı ticket size atandı.");
    }

    public void ticketUpdated(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_UPDATED, "Ticket güncellendi", "TAL-" + ticket.getId() + " numaralı ticket güncellendi."));
    }

    public void ticketDeleted(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.TICKET_DELETED, "Ticket silindi", "TAL-" + ticket.getId() + " numaralı ticket silindi."));
    }

    public void commentAdded(Ticket ticket, User actor) {
        recipients(ticket, actor).forEach(u -> publish(ticket, actor, u, NotificationType.COMMENT_ADDED, "Yeni yorum eklendi", "TAL-" + ticket.getId() + " numaralı ticket'a " + actor.getName() + " tarafından yeni yorum eklendi."));
    }

    public void slaAlert(Ticket ticket, NotificationType type, String title, String message) {
        Set<User> recipients = new LinkedHashSet<>();
        if (ticket.getAssignedTo() != null) recipients.add(ticket.getAssignedTo());
        recipients.addAll(users.findAllByRoleIn(List.of(Role.MANAGER, Role.ADMIN)));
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

    private void publish(Ticket ticket, User actor, User recipient, NotificationType type, String title, String message) {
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

    public NotificationResponse toResponse(Notification n) {
        User actor = n.getActor();
        return new NotificationResponse(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.getTicket() == null ? null : n.getTicket().getId(), actor == null ? null : actor.getId(), actor == null ? "Sistem" : actor.getName() + " " + actor.getSurname(), n.getReadAt() != null, n.getCreatedAt());
    }
}
