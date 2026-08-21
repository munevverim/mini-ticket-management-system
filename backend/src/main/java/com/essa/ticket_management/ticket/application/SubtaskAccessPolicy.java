package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.SubtaskOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.Permission;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class SubtaskAccessPolicy {
    public void requireCreate(Ticket ticket, User actor) {
        if (!hasPermission(actor, Permission.SUBTASK_MANAGE_ANY) && !ticket.isAssignedTo(actor)) {
            deny(ticket.getId());
        }
    }

    public void requireAssign(Long ticketId, User actor) {
        if (!hasPermission(actor, Permission.SUBTASK_ASSIGN)) deny(ticketId);
    }

    public void requireUpdate(Subtask subtask, User actor) {
        if (!hasPermission(actor, Permission.SUBTASK_MANAGE_ANY) && !isSameUser(subtask.getCreatedBy(), actor)
                && !isSameUser(subtask.getAssignedTo(), actor)) deny(subtask.getTicket().getId());
    }

    public void requireStatusChange(Subtask subtask, User actor) {
        if (!hasPermission(actor, Permission.SUBTASK_MANAGE_ANY) && !isSameUser(subtask.getAssignedTo(), actor)) {
            deny(subtask.getTicket().getId());
        }
    }

    public void requireDelete(Subtask subtask, User actor) {
        if (!hasPermission(actor, Permission.SUBTASK_MANAGE_ANY) && !isSameUser(subtask.getCreatedBy(), actor)) {
            deny(subtask.getTicket().getId());
        }
    }

    private boolean hasPermission(User user, Permission permission) {
        return user != null && user.getRole().hasPermission(permission);
    }

    private boolean isSameUser(User participant, User actor) {
        return participant != null && actor != null && participant.getId() != null
                && participant.getId().equals(actor.getId());
    }

    private void deny(Long ticketId) {
        throw new SubtaskOperationForbiddenException(ticketId);
    }
}
