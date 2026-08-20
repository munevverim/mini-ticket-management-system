package com.essa.ticket_management.ticket.mapper;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

import java.util.Comparator;
@Component
public class TicketMapper {
    public TicketResponse toResponse(Ticket ticket) {
        return new TicketResponse(ticket.getId(), ticket.getTitle(), ticket.getDescription(), ticket.getStatus(),
                ticket.getPriority(), new TicketCategoryResponse(ticket.getCategory().getId(), ticket.getCategory().getCode(),
                ticket.getCategory().getName(), java.util.List.of()),
                new TicketSubcategoryResponse(ticket.getSubcategory().getId(), ticket.getSubcategory().getCode(), ticket.getSubcategory().getName()),
                toUser(ticket.getCreatedBy()),
                ticket.getAssignees().stream()
                        .sorted(Comparator.comparing(User::getName).thenComparing(User::getSurname))
                        .map(this::toUser).toList(),
                ticket.getCreatedAt(), ticket.getUpdatedAt());
    }
    private TicketUserResponse toUser(User user) {
        return user == null ? null : new TicketUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail());
    }
}
