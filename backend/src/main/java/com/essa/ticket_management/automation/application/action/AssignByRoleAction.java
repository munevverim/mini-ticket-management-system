package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
class AssignByRoleAction implements AutomationAction {
    private final UserRepository users;
    private final TicketAssignmentApplier applier;

    @Override
    public ActionType type() { return ActionType.ASSIGN_BY_ROLE; }

    @Override
    public void execute(Ticket ticket, ActionSpec spec, User systemActor) {
        Long roleId = Long.valueOf(spec.requireParam("roleId"));
        Set<User> members = new LinkedHashSet<>(users.findAllByRole_Id(roleId));
        if (members.isEmpty()) return;
        applier.assign(ticket, members, systemActor);
    }
}
