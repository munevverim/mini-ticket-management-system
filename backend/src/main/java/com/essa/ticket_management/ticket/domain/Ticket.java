package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.shared.persistence.BaseEntity;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.util.LinkedHashSet;
import java.util.Set;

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
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "ticket_assignees",
            joinColumns = @JoinColumn(name = "ticket_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"))
    // Fetch-joining a collection alongside a Pageable query forces Hibernate to paginate
    // in memory, so a page of tickets still lazy-loads assignees one ticket at a time.
    // @BatchSize turns that into one `where ticket_id in (...)` query per page instead of N.
    @org.hibernate.annotations.BatchSize(size = 25)
    private Set<User> assignees = new LinkedHashSet<>();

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

    public void assign(User user) { ensureEditable(); assignees.add(user); }

    public void unassign(User user) { ensureEditable(); assignees.remove(user); }

    public void reassign(Set<User> newAssignees) {
        ensureEditable();
        assignees.clear();
        assignees.addAll(newAssignees);
    }

    public boolean isAssignedTo(User user) {
        if (user == null || user.getId() == null) return false;
        return assignees.stream().anyMatch(assignee -> user.getId().equals(assignee.getId()));
    }

    public void changeStatus(TicketStatus target) {
        ensureEditable();
        if (!status.canTransitionTo(target)) throw new InvalidTicketStatusTransitionException(status, target);
        if (assignees.isEmpty()) throw new TicketAssignmentRequiredException(getId());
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

    public void ensureSubtasksEditable() {
        if (status != TicketStatus.OPEN && status != TicketStatus.IN_PROGRESS) {
            throw new SubtaskTicketNotEditableException(getId(), status);
        }
    }

    public void ensureAllowsSubtaskTransition(SubtaskStatus target, Long subtaskId, boolean assigned) {
        ensureSubtasksEditable();
        if (target == SubtaskStatus.IN_PROGRESS || target == SubtaskStatus.COMPLETED) {
            if (status != TicketStatus.IN_PROGRESS) {
                throw new SubtaskRequiresTicketInProgressException(getId(), status);
            }
        }
        if (target == SubtaskStatus.IN_PROGRESS && !assigned) {
            throw new SubtaskAssignmentRequiredException(subtaskId);
        }
    }
}
