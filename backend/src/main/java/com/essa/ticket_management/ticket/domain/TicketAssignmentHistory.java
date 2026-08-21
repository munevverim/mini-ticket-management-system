package com.essa.ticket_management.ticket.domain;

import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "ticket_assignment_history")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketAssignmentHistory {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id")
    private Ticket ticket;
    @Column(name = "ticket_reference", nullable = false)
    private Long ticketReference;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by")
    private User assignedBy;
    @Column(name = "unassigned_at")
    private Instant unassignedAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "unassigned_by")
    private User unassignedBy;

    public TicketAssignmentHistory(Ticket ticket, User user, User assignedBy, Instant assignedAt) {
        this.ticket = ticket;
        this.ticketReference = ticket.getId();
        this.user = user;
        this.assignedBy = assignedBy;
        this.assignedAt = assignedAt;
    }

    public void close(User unassignedBy, Instant unassignedAt) {
        this.unassignedBy = unassignedBy;
        this.unassignedAt = unassignedAt;
    }
}
