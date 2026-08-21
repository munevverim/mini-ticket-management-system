package com.essa.ticket_management.ticket.mapper;

import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import com.essa.ticket_management.user.domain.User;

public final class TicketUserMapper {
    private TicketUserMapper() {}

    public static TicketUserResponse toUser(User user) {
        return user == null ? null : new TicketUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail());
    }
}
