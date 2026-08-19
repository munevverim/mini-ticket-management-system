package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.SubtaskOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class SubtaskAccessPolicy {
    public void requireCreate(Ticket ticket, User actor) {
        if (!hasManagementPrivileges(actor) && !isSameUser(ticket.getAssignedTo(), actor)) {
            deny(ticket.getId());
        }
    }

    public void requireAssign(Long ticketId, User actor) {
        if (!hasManagementPrivileges(actor)) deny(ticketId);
    }

    public void requireUpdate(Subtask subtask, User actor) {
        if (!hasManagementPrivileges(actor) && !isSameUser(subtask.getCreatedBy(), actor)
                && !isSameUser(subtask.getAssignedTo(), actor)) deny(subtask.getTicket().getId());
    }

    public void requireStatusChange(Subtask subtask, User actor) {
        if (!hasManagementPrivileges(actor) && !isSameUser(subtask.getAssignedTo(), actor)) {
            deny(subtask.getTicket().getId());
        }
    }

    public void requireDelete(Subtask subtask, User actor) {
        if (!hasManagementPrivileges(actor) && !isSameUser(subtask.getCreatedBy(), actor)) {
            deny(subtask.getTicket().getId());
        }
    }

    private boolean hasManagementPrivileges(User user) {
        return user != null && user.getRole().hasManagementPrivileges();
    }

    private boolean isSameUser(User participant, User actor) {
        return participant != null && actor != null && participant.getId() != null
                && participant.getId().equals(actor.getId());
    }

    private void deny(Long ticketId) {
        throw new SubtaskOperationForbiddenException(ticketId);
    }
}
