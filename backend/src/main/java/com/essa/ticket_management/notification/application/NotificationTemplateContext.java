package com.essa.ticket_management.notification.application;

import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;

public record NotificationTemplateContext(
        Ticket ticket,
        User actor,
        Subtask subtask,
        String reason
) {
    public static NotificationTemplateContext ticket(Ticket ticket, User actor) {
        return new NotificationTemplateContext(ticket, actor, null, null);
    }

    public static NotificationTemplateContext ticketReopened(Ticket ticket, User actor, String reason) {
        return new NotificationTemplateContext(ticket, actor, null, reason);
    }

    public static NotificationTemplateContext subtask(Subtask subtask, User actor) {
        return new NotificationTemplateContext(subtask.getTicket(), actor, subtask, null);
    }
}
