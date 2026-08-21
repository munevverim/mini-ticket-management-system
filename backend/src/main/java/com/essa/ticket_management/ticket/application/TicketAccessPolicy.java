package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.TicketAccessForbiddenException;
import com.essa.ticket_management.ticket.application.exception.TicketOperationForbiddenException;
import com.essa.ticket_management.ticket.application.exception.TicketReopenForbiddenException;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.user.domain.Permission;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class TicketAccessPolicy {
    public boolean canView(Ticket ticket, User user) {
        return hasPermission(user, Permission.TICKET_VIEW_ANY) || isCreator(ticket, user) || isAssignee(ticket, user);
    }
    public void requireView(Ticket ticket, User user) {
        if (!canView(ticket, user)) throw new TicketAccessForbiddenException(ticket.getId());
    }
    public void requireComment(Ticket ticket, User user) {
        requireView(ticket, user);
        ticket.ensureEditable();
    }

    public void requireUpdate(Ticket ticket, User user) {
        if (!hasPermission(user, Permission.TICKET_UPDATE_ANY) && !isCreator(ticket, user)) deny(ticket.getId());
    }

    public void requireDelete(Ticket ticket, User user) {
        if (!hasPermission(user, Permission.TICKET_DELETE_ANY) && !isCreator(ticket, user)) deny(ticket.getId());
    }

    public void requireAssign(Long ticketId, User user) {
        if (!hasPermission(user, Permission.TICKET_ASSIGN)) deny(ticketId);
    }

    public void requireStatusChange(Ticket ticket, User user, TicketStatus target) {
        boolean management = hasPermission(user, Permission.TICKET_STATUS_CHANGE_ANY);
        boolean creator = isCreator(ticket, user);
        boolean assignee = isAssignee(ticket, user);
        boolean allowed = switch (ticket.getStatus()) {
            case OPEN -> target == TicketStatus.IN_PROGRESS && (management || assignee);
            case IN_PROGRESS -> target == TicketStatus.RESOLVED && (management || assignee);
            case RESOLVED -> target == TicketStatus.CLOSED && (management || creator);
            case CLOSED -> false;
        };
        if (!allowed) deny(ticket.getId());
    }

    public void requireReopen(Ticket ticket, User user) {
        if (!hasPermission(user, Permission.TICKET_REOPEN_ANY) && !isCreator(ticket, user)) {
            throw new TicketReopenForbiddenException(ticket.getId());
        }
    }

    private boolean hasPermission(User user, Permission permission) {
        return user != null && user.getRole().hasPermission(permission);
    }

    private boolean isCreator(Ticket ticket, User user) {
        return isSameUser(ticket.getCreatedBy(), user);
    }

    private boolean isAssignee(Ticket ticket, User user) {
        return ticket.isAssignedTo(user);
    }

    private boolean isSameUser(User participant, User user) {
        return participant != null && user != null && participant.getId() != null
                && participant.getId().equals(user.getId());
    }

    private void deny(Long ticketId) {
        throw new TicketOperationForbiddenException(ticketId);
    }
}
