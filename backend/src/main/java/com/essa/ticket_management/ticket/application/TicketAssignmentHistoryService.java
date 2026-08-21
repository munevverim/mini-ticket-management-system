package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketAssignmentHistory;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketAssignmentHistoryRepository;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class TicketAssignmentHistoryService {
    private final TicketAssignmentHistoryRepository history;
    private final Clock clock;
    private final EntityManager entityManager;

    /**
     * Opens a period for every assignee newly added and closes the period for every assignee
     * removed, based on the difference between the previous and the new assignee set. A user
     * present in both sets is left untouched, so a single ticket/user pair is never closed and
     * reopened within the same call — the only case the uk_ticket_assignment_history_open partial
     * unique index would conflict on.
     */
    public void applyChanges(Ticket ticket, User actor, Set<User> previousAssignees, Set<User> newAssignees) {
        Instant now = clock.instant();
        List<TicketAssignmentHistory> touched = new ArrayList<>();

        Set<User> removed = new LinkedHashSet<>(previousAssignees);
        removed.removeIf(newAssignees::contains);
        for (User user : removed) {
            history.findByTicketReferenceAndUser_IdAndUnassignedAtIsNull(ticket.getId(), user.getId())
                    .ifPresent(period -> { period.close(actor, now); touched.add(period); });
        }

        Set<User> added = new LinkedHashSet<>(newAssignees);
        added.removeIf(previousAssignees::contains);
        for (User user : added) {
            touched.add(history.save(new TicketAssignmentHistory(ticket, user, actor, now)));
        }

        if (touched.isEmpty()) return;
        // Flush the closed periods' updates before detaching (they're not IDENTITY-backed, so
        // unlike the new rows above their write is otherwise deferred), then detach everything:
        // see TicketHistoryService.record() for why a same-transaction ticket deletion needs this.
        history.flush();
        touched.forEach(entityManager::detach);
    }
}
