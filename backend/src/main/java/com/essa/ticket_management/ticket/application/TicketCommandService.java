package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;
import com.essa.ticket_management.ticket.domain.SubtaskStatus;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.sla.application.SlaTrackingService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
@Service
@RequiredArgsConstructor
public class TicketCommandService {
    private static final Logger log = LoggerFactory.getLogger(TicketCommandService.class);
    private final TicketRepository tickets;
    private final UserRepository users;
    private final CurrentUserProvider currentUserProvider;
    private final TicketMapper mapper;
    private final NotificationService notificationService;
    private final SlaTrackingService slaTrackingService;
    private final TicketCatalogService catalogService;
    private final TicketHistoryService historyService;
    private final TicketAccessPolicy accessPolicy;
    private final SubtaskRepository subtasks;

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        User actor=currentUserProvider.get();
        User assignee = null;
        if (request.assigneeId() != null) {
            accessPolicy.requireAssign(null, actor);
            assignee = users.findById(request.assigneeId())
                    .orElseThrow(() -> new UserNotFoundException(request.assigneeId()));
        }
        var selection = catalogService.requireActiveSelection(request.categoryId(), request.subcategoryId());
        Ticket ticket=tickets.save(new Ticket(request.title().trim(),request.description().trim(),request.priority(),
                selection.category(), selection.subcategory(), actor));
        slaTrackingService.start(ticket);
        historyService.record(ticket, actor, TicketHistoryEventType.CREATED, null, ticket.getTitle());
        if (assignee != null) ticket.assignTo(assignee);
        if (assignee != null) historyService.record(ticket, actor, TicketHistoryEventType.ASSIGNED, null,
                assignee.getName() + " " + assignee.getSurname());
        notificationService.ticketCreated(ticket,actor);
        if (assignee != null) notificationService.ticketAssigned(ticket,actor,assignee);
        log.info("Ticket created. ticketId={}, createdBy={}, priority={}", ticket.getId(), actor.getId(), ticket.getPriority());
        if (assignee != null) log.info("Ticket assigned during creation. ticketId={}, actorId={}, assigneeId={}",
                ticket.getId(), actor.getId(), assignee.getId());
        if(ticket.getPriority().requiresAttentionLog())
            log.warn("High-priority ticket created. ticketId={}, priority={}, createdBy={}",ticket.getId(),ticket.getPriority(),actor.getId());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse update(Long id,UpdateTicketRequest request) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); accessPolicy.requireUpdate(ticket,actor);
        var selection = catalogService.requireActiveSelection(request.categoryId(), request.subcategoryId());
        String oldValue = ticket.getTitle() + " | " + ticket.getPriority() + " | " + ticket.getCategory().getName() + " / " + ticket.getSubcategory().getName();
        ticket.update(request.title().trim(),request.description().trim(),request.priority(), selection.category(), selection.subcategory());
        String newValue = ticket.getTitle() + " | " + ticket.getPriority() + " | " + ticket.getCategory().getName() + " / " + ticket.getSubcategory().getName();
        historyService.record(ticket, actor, TicketHistoryEventType.UPDATED, oldValue, newValue);
        notificationService.ticketUpdated(ticket,actor);
        log.info("Ticket updated. ticketId={}, actorId={}, priority={}", ticket.getId(), actor.getId(), ticket.getPriority());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public void delete(Long id) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); accessPolicy.requireDelete(ticket,actor); ticket.ensureEditable();
        historyService.record(ticket, actor, TicketHistoryEventType.DELETED, ticket.getStatus().name(), null);
        notificationService.ticketDeleted(ticket,actor); tickets.delete(ticket);
        log.info("Ticket deleted. ticketId={}, actorId={}", ticket.getId(), actor.getId());
    }
    @Transactional
    public TicketResponse assign(Long id,AssignTicketRequest request) {
        Ticket ticket=findForUpdate(id); User actor=currentUserProvider.get();
        accessPolicy.requireAssign(id, actor);
        User previousAssignee = ticket.getAssignedTo();
        User assignee=users.findById(request.userId()).orElseThrow(()->new UserNotFoundException(request.userId()));
        ticket.assignTo(assignee);
        historyService.record(ticket, actor, TicketHistoryEventType.ASSIGNED,
                previousAssignee == null ? null : previousAssignee.getName() + " " + previousAssignee.getSurname(),
                assignee.getName() + " " + assignee.getSurname());
        notificationService.ticketAssigned(ticket,actor,assignee);
        log.info("Ticket assigned. ticketId={}, actorId={}, assigneeId={}", ticket.getId(), actor.getId(), assignee.getId());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse changeStatus(Long id,ChangeTicketStatusRequest request) {
        Ticket ticket=findForUpdate(id); User actor=currentUserProvider.get(); accessPolicy.requireStatusChange(ticket,actor,request.status());
        if ((request.status() == TicketStatus.RESOLVED || request.status() == TicketStatus.CLOSED)
                && subtasks.existsByTicketIdAndStatusIn(id,
                java.util.Set.of(SubtaskStatus.TODO, SubtaskStatus.IN_PROGRESS))) {
            throw new TicketHasIncompleteSubtasksException(id);
        }
        TicketStatus previousStatus = ticket.getStatus();
        ticket.changeStatus(request.status());
        historyService.record(ticket, actor, TicketHistoryEventType.STATUS_CHANGED, previousStatus.name(), request.status().name());
        slaTrackingService.recordStatusTransition(ticket, request.status(), actor);
        notificationService.ticketUpdated(ticket,actor);
        log.info("Ticket status changed. ticketId={}, actorId={}, from={}, to={}", ticket.getId(), actor.getId(), previousStatus, request.status());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse reopen(Long id, ReopenTicketRequest request) {
        Ticket ticket = findForUpdate(id);
        User actor = currentUserProvider.get();
        accessPolicy.requireReopen(ticket, actor);
        String reason = request.reason().trim();
        ticket.reopen();
        slaTrackingService.recordReopen(ticket, actor);
        historyService.recordReopen(ticket, actor, reason);
        notificationService.ticketReopened(ticket, actor, reason);
        log.info("Ticket reopened. ticketId={}, actorId={}, reasonLength={}",
                ticket.getId(), actor.getId(), reason.length());
        return mapper.toResponse(ticket);
    }
    private Ticket find(Long id){return tickets.findDetailedById(id).orElseThrow(()->new TicketNotFoundException(id));}
    private Ticket findForUpdate(Long id){return tickets.findDetailedByIdForUpdate(id).orElseThrow(()->new TicketNotFoundException(id));}
}
