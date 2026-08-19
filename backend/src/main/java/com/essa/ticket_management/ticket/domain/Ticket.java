package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tickets")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ticket extends BaseEntity {
    @Version
    @Column(nullable = false)
    private Long version;

    @Column(nullable = false, length = 200)
    private String title;
    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketStatus status;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TicketPriority priority;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private TicketCategory category;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subcategory_id", nullable = false)
    private TicketSubcategory subcategory;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    public Ticket(String title, String description, TicketPriority priority, TicketCategory category,
                  TicketSubcategory subcategory, User createdBy) {
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.subcategory = subcategory;
        this.createdBy = createdBy;
        this.status = TicketStatus.OPEN;
    }

    public void update(String title, String description, TicketPriority priority,
                       TicketCategory category, TicketSubcategory subcategory) {
        ensureEditable();
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.category = category;
        this.subcategory = subcategory;
    }

    public void assignTo(User user) { ensureEditable(); this.assignedTo = user; }

    public void changeStatus(TicketStatus target) {
        ensureEditable();
        if (!status.canTransitionTo(target)) throw new InvalidTicketStatusTransitionException(status, target);
        if (assignedTo == null) throw new TicketAssignmentRequiredException(getId());
        status = target;
    }

    public void reopen() {
        if (status != TicketStatus.CLOSED) {
            throw new TicketReopenNotAllowedException(getId(), status);
        }
        status = TicketStatus.OPEN;
    }

    public void ensureEditable() {
        if (status == TicketStatus.CLOSED) throw new TicketClosedException(getId());
    }
}
