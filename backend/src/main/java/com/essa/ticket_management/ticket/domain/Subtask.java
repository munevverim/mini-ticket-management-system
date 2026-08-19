package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.ticket.application.exception.InvalidSubtaskStatusTransitionException;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "subtasks")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Subtask extends BaseEntity {
    @Version
    @Column(nullable = false)
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ticket_id", nullable = false)
    private Ticket ticket;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private SubtaskStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(name = "completed_at")
    private Instant completedAt;

    public Subtask(Ticket ticket, String title, String description, User createdBy, User assignedTo) {
        this.ticket = ticket;
        this.title = title;
        this.description = description;
        this.createdBy = createdBy;
        this.assignedTo = assignedTo;
        this.status = SubtaskStatus.TODO;
    }

    public void update(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public void assignTo(User user) {
        this.assignedTo = user;
    }

    public void unassign() {
        this.assignedTo = null;
    }

    public void changeStatus(SubtaskStatus target, Instant occurredAt) {
        if (!status.canTransitionTo(target)) {
            throw new InvalidSubtaskStatusTransitionException(getId(), status, target);
        }

        status = target;
        completedAt = target == SubtaskStatus.COMPLETED ? occurredAt : null;
    }
}
