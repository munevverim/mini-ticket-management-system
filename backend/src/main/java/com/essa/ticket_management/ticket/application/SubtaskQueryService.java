package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.SubtaskResponse;
import com.essa.ticket_management.ticket.application.exception.SubtaskNotFoundException;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.SubtaskMapper;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubtaskQueryService {
    private final TicketRepository tickets;
    private final SubtaskRepository subtasks;
    private final CurrentUserProvider currentUserProvider;
    private final TicketAccessPolicy ticketAccessPolicy;
    private final SubtaskMapper mapper;

    @Transactional(readOnly = true)
    public List<SubtaskResponse> listByTicket(Long ticketId) {
        Ticket ticket = tickets.findDetailedById(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        ticketAccessPolicy.requireView(ticket, currentUserProvider.get());
        return subtasks.findAllByTicketIdOrderByCreatedAtAscIdAsc(ticketId).stream().map(mapper::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Subtask requireAccessible(Long subtaskId) {
        Subtask subtask = subtasks.findById(subtaskId).orElseThrow(() -> new SubtaskNotFoundException(subtaskId));
        User actor = currentUserProvider.get();
        ticketAccessPolicy.requireView(subtask.getTicket(), actor);
        return subtask;
    }
}
