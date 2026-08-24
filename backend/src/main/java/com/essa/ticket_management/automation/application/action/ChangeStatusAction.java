package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.sla.application.SlaTrackingService;
import com.essa.ticket_management.ticket.application.TicketHistoryService;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class ChangeStatusAction implements AutomationAction {
    private final TicketHistoryService historyService;
    private final SlaTrackingService slaTrackingService;
    private final NotificationService notificationService;

    @Override
    public ActionType type() { return ActionType.CHANGE_STATUS; }

    @Override
    public void execute(Ticket ticket, ActionSpec spec, User systemActor) {
        TicketStatus target = TicketStatus.valueOf(spec.requireParam("status"));
        TicketStatus previous = ticket.getStatus();
        if (previous == target) return;
        ticket.changeStatus(target);
        historyService.record(ticket, systemActor, TicketHistoryEventType.STATUS_CHANGED, previous.name(), target.name());
        slaTrackingService.recordStatusTransition(ticket, target, systemActor);
        notificationService.ticketUpdated(ticket, systemActor);
    }
}
