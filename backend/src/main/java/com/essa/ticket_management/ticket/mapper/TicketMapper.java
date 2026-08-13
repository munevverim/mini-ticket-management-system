package com.essa.ticket_management.ticket.mapper;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;
@Component
public class TicketMapper {
    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(), ticket.getStatus(),
                ticket.getPriority(), toUser(ticket.getCreatedBy()), toUser(ticket.getAssignedTo()),
                ticket.getCreatedAt(), ticket.getUpdatedAt());
    }
    private TicketUserResponse toUser(User user) {
        return user == null ? null : new TicketUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail());
    }
}
