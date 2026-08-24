package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.application.exception.SubtaskNotFoundException;
import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.SubtaskHistoryEventType;
import com.essa.ticket_management.ticket.domain.SubtaskStatus;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.SubtaskMapper;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;

@Service
@RequiredArgsConstructor
public class SubtaskCommandService {
    private final TicketRepository tickets;
    private final SubtaskRepository subtasks;
    private final UserRepository users;
    private final CurrentUserProvider currentUserProvider;
    private final SubtaskAccessPolicy accessPolicy;
    private final SubtaskMapper mapper;
    private final SubtaskHistoryService historyService;
    private final com.essa.ticket_management.notification.application.NotificationService notificationService;
    private final Clock clock;

    @Transactional
    public SubtaskResponse create(Long ticketId, CreateSubtaskRequest request) {
        Ticket ticket = tickets.findDetailedByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
        User actor = currentUserProvider.get();

        accessPolicy.requireCreate(ticket, actor);
        ticket.ensureSubtasksEditable();

        User assignee = resolveAssignee(ticket, actor, request);
        Subtask subtask = subtasks.save(new Subtask(
                ticket,
                request.title().trim(),
                trimToNull(request.description()),
                actor,
                assignee
        ));
        historyService.record(subtask, actor, SubtaskHistoryEventType.CREATED, null, subtask.getTitle());
        if (assignee != null) notificationService.subtaskAssigned(subtask, actor, assignee);

        return mapper.toResponse(subtask);
    }

    @Transactional
    public SubtaskResponse update(Long subtaskId, UpdateSubtaskRequest request) {
        Subtask subtask = findForUpdate(subtaskId);
        User actor = currentUserProvider.get();
        accessPolicy.requireUpdate(subtask, actor);
        lockTicket(subtask).ensureSubtasksEditable();
        String oldValue = subtask.getTitle() + " | " + nullToEmpty(subtask.getDescription());
        subtask.update(request.title().trim(), trimToNull(request.description()));
        historyService.record(subtask, actor, SubtaskHistoryEventType.UPDATED, oldValue,
                subtask.getTitle() + " | " + nullToEmpty(subtask.getDescription()));
        return mapper.toResponse(subtask);
    }

    @Transactional
    public SubtaskResponse assign(Long subtaskId, AssignSubtaskRequest request) {
        Subtask subtask = findForUpdate(subtaskId);
        User actor = currentUserProvider.get();
        accessPolicy.requireAssign(subtask.getTicket().getId(), actor);
        lockTicket(subtask).ensureSubtasksEditable();
        User previous = subtask.getAssignedTo();
        User assignee = users.findById(request.userId()).orElseThrow(() -> new UserNotFoundException(request.userId()));
        subtask.assignTo(assignee);
        historyService.record(subtask, actor, SubtaskHistoryEventType.ASSIGNED, userName(previous), userName(assignee));
        notificationService.subtaskAssigned(subtask, actor, assignee);
        return mapper.toResponse(subtask);
    }

    @Transactional
    public SubtaskResponse unassign(Long subtaskId) {
        Subtask subtask = findForUpdate(subtaskId);
        User actor = currentUserProvider.get();
        accessPolicy.requireAssign(subtask.getTicket().getId(), actor);
        lockTicket(subtask).ensureSubtasksEditable();
        String previous = userName(subtask.getAssignedTo());
        subtask.unassign();
        historyService.record(subtask, actor, SubtaskHistoryEventType.UNASSIGNED, previous, null);
        return mapper.toResponse(subtask);
    }

    @Transactional
    public SubtaskResponse changeStatus(Long subtaskId, ChangeSubtaskStatusRequest request) {
        Subtask subtask = findForUpdate(subtaskId);
        User actor = currentUserProvider.get();
        accessPolicy.requireStatusChange(subtask, actor);
        Ticket ticket = lockTicket(subtask);
        ticket.ensureAllowsSubtaskTransition(request.status(), subtask.getId(), subtask.getAssignedTo() != null);
        SubtaskStatus previous = subtask.getStatus();
        subtask.changeStatus(request.status(), clock.instant());
        historyService.recordStatusChange(subtask, actor, previous);
        if (request.status() == SubtaskStatus.COMPLETED) notificationService.subtaskCompleted(subtask, actor);
        else if (previous == SubtaskStatus.COMPLETED) notificationService.subtaskReopened(subtask, actor);
        return mapper.toResponse(subtask);
    }

    @Transactional
    public void delete(Long subtaskId) {
        Subtask subtask = findForUpdate(subtaskId);
        User actor = currentUserProvider.get();
        accessPolicy.requireDelete(subtask, actor);
        lockTicket(subtask).ensureSubtasksEditable();
        historyService.record(subtask, actor, SubtaskHistoryEventType.DELETED, subtask.getTitle(), null);
        subtasks.delete(subtask);
    }

    private User resolveAssignee(Ticket ticket, User actor, CreateSubtaskRequest request) {
        if (request.assigneeId() == null) return null;

        accessPolicy.requireAssign(ticket.getId(), actor);
        return users.findById(request.assigneeId())
                .orElseThrow(() -> new UserNotFoundException(request.assigneeId()));
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Subtask findForUpdate(Long id) {
        return subtasks.findDetailedByIdForUpdate(id).orElseThrow(() -> new SubtaskNotFoundException(id));
    }

    private Ticket lockTicket(Subtask subtask) {
        Long ticketId = subtask.getTicket().getId();
        return tickets.findDetailedByIdForUpdate(ticketId)
                .orElseThrow(() -> new TicketNotFoundException(ticketId));
    }

    private String userName(User user) {
        return user == null ? null : user.getName() + " " + user.getSurname();
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
