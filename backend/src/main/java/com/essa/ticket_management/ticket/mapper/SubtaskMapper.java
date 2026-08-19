package com.essa.ticket_management.ticket.mapper;

import com.essa.ticket_management.ticket.api.dto.SubtaskResponse;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class SubtaskMapper {
    public SubtaskResponse toResponse(Subtask subtask) {
        return new SubtaskResponse(
                subtask.getId(),
                subtask.getTicket().getId(),
                subtask.getTitle(),
                subtask.getDescription(),
                subtask.getStatus(),
                toUser(subtask.getCreatedBy()),
                toUser(subtask.getAssignedTo()),
                subtask.getCompletedAt(),
                subtask.getCreatedAt(),
                subtask.getUpdatedAt()
        );
    }

    private TicketUserResponse toUser(User user) {
        return user == null ? null
                : new TicketUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail());
    }
}
