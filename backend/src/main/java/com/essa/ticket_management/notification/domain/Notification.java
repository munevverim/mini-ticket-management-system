package com.essa.ticket_management.notification.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "recipient_id")
    private User recipient;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id")
    private User actor;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private NotificationType type;
    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, length = 1000)
    private String message;
    @Column(name = "read_at")
    private Instant readAt;

    public Notification(User recipient, User actor, Ticket ticket, NotificationType type, String title, String message) {
        this.recipient = recipient;
        this.actor = actor;
        this.ticket = ticket;
        this.type = type;
        this.title = title;
        this.message = message;
    }

    public void markRead() {
        if (readAt == null) readAt = Instant.now();
    }
}
