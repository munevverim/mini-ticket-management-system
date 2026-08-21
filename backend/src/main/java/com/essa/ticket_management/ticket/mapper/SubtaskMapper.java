package com.essa.ticket_management.ticket.mapper;

import com.essa.ticket_management.ticket.api.dto.SubtaskResponse;
import com.essa.ticket_management.ticket.domain.Subtask;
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
                TicketUserMapper.toUser(subtask.getCreatedBy()),
                TicketUserMapper.toUser(subtask.getAssignedTo()),
                subtask.getCompletedAt(),
                subtask.getCreatedAt(),
                subtask.getUpdatedAt()
        );
    }
}
