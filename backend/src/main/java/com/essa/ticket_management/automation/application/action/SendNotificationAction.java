package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
class SendNotificationAction implements AutomationAction {
    private final UserRepository users;
    private final NotificationService notificationService;

    @Override
    public ActionType type() { return ActionType.SEND_NOTIFICATION; }

    @Override
    public void execute(Ticket ticket, ActionSpec spec, User systemActor) {
        String title = spec.requireParam("title");
        String message = spec.requireParam("message");
        recipients(ticket, spec.param("roleId")).forEach(recipient ->
                notificationService.automationAlert(ticket, recipient, title, message));
    }

    private Set<User> recipients(Ticket ticket, String roleId) {
        if (roleId != null && !roleId.isBlank()) {
            return new LinkedHashSet<>(users.findAllByRole_Id(Long.valueOf(roleId)));
        }
        Set<User> recipients = new LinkedHashSet<>(ticket.getAssignees());
        if (ticket.getCreatedBy() != null) recipients.add(ticket.getCreatedBy());
        return recipients;
    }
}
