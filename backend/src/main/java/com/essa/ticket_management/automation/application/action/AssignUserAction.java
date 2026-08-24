package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
class AssignUserAction implements AutomationAction {
    private final UserRepository users;
    private final TicketAssignmentApplier applier;

    @Override
    public ActionType type() { return ActionType.ASSIGN_USER; }

    @Override
    public void execute(Ticket ticket, ActionSpec spec, User systemActor) {
        UUID userId = UUID.fromString(spec.requireParam("userId"));
        User user = users.findById(userId)
                .orElseThrow(() -> new IllegalStateException("Automation action ASSIGN_USER: user not found: " + userId));
        applier.assign(ticket, Set.of(user), systemActor);
    }
}
