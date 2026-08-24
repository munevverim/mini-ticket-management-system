package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.ticket.application.TicketAssignmentHistoryService;
import com.essa.ticket_management.ticket.application.TicketHistoryService;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/** Shared by {@link AssignUserAction} and {@link AssignByRoleAction} so both add assignees the same way TicketCommandService does. */
@Component
@RequiredArgsConstructor
class TicketAssignmentApplier {
    private final TicketHistoryService historyService;
    private final TicketAssignmentHistoryService assignmentHistoryService;
    private final NotificationService notificationService;

    void assign(Ticket ticket, Set<User> usersToAdd, User systemActor) {
        Set<User> previous = new LinkedHashSet<>(ticket.getAssignees());
        Set<User> added = new LinkedHashSet<>(usersToAdd);
        added.removeIf(previous::contains);
        if (added.isEmpty()) return;

        added.forEach(ticket::assign);
        Set<User> current = new LinkedHashSet<>(ticket.getAssignees());
        historyService.record(ticket, systemActor, TicketHistoryEventType.ASSIGNED,
                previous.isEmpty() ? null : names(previous), names(current));
        assignmentHistoryService.applyChanges(ticket, systemActor, previous, current);
        added.forEach(assignee -> notificationService.ticketAssigned(ticket, systemActor, assignee));
    }

    private String names(Set<User> users) {
        return users.stream().map(user -> user.getName() + " " + user.getSurname()).collect(Collectors.joining(", "));
    }
}
