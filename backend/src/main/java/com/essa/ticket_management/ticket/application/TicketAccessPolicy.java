package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.TicketAccessForbiddenException;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class TicketAccessPolicy {
    public boolean canView(Ticket ticket, User user) {
        return isManagerOrAdmin(user) || isSameUser(ticket.getCreatedBy(), user) || isSameUser(ticket.getAssignedTo(), user);
    }
    public void requireView(Ticket ticket, User user) {
        if (!canView(ticket, user)) throw new TicketAccessForbiddenException(ticket.getId());
    }
    public void requireComment(Ticket ticket, User user) {
        requireView(ticket, user);
        ticket.ensureEditable();
    }
    private boolean isManagerOrAdmin(User user) { return user.getRole() == Role.MANAGER || user.getRole() == Role.ADMIN; }
    private boolean isSameUser(User participant, User user) { return participant != null && participant.getId().equals(user.getId()); }
}
