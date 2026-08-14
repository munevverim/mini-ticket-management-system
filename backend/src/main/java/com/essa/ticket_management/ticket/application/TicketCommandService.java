package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketStatus;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.notification.application.NotificationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class TicketCommandService {
    private static final Logger log = LoggerFactory.getLogger(TicketCommandService.class);
    private final TicketRepository tickets;
    private final UserRepository users;
    private final CurrentUserProvider currentUserProvider;
    private final TicketMapper mapper;
    private final NotificationService notificationService;

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        User actor=currentUserProvider.get();
        User assignee = null;
        if (request.assigneeId() != null) {
            if (actor.getRole() != Role.MANAGER && actor.getRole() != Role.ADMIN) {
                log.warn("Ticket creation with assignee denied. actorId={}, role={}, assigneeId={}",
                        actor.getId(), actor.getRole(), request.assigneeId());
                throw new TicketOperationForbiddenException(null);
            }
            assignee = users.findById(request.assigneeId())
                    .orElseThrow(() -> new UserNotFoundException(request.assigneeId()));
        }
        Ticket ticket=tickets.save(new Ticket(request.title().trim(),request.description().trim(),request.priority(),actor));
        if (assignee != null) ticket.assignTo(assignee);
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
        Ticket ticket=find(id); User actor=currentUserProvider.get(); ensureOwnerOrAdmin(ticket,actor);
        ticket.update(request.title().trim(),request.description().trim(),request.priority());
        notificationService.ticketUpdated(ticket,actor);
        log.info("Ticket updated. ticketId={}, actorId={}, priority={}", ticket.getId(), actor.getId(), ticket.getPriority());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public void delete(Long id) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); ensureOwnerOrAdmin(ticket,actor); ticket.ensureEditable(); notificationService.ticketDeleted(ticket,actor); tickets.delete(ticket);
        log.info("Ticket deleted. ticketId={}, actorId={}", ticket.getId(), actor.getId());
    }
    @Transactional
    public TicketResponse assign(Long id,AssignTicketRequest request) {
        Ticket ticket=findForUpdate(id); User actor=currentUserProvider.get();
        if(actor.getRole()!=Role.MANAGER && actor.getRole()!=Role.ADMIN) {
            log.warn("Ticket assignment denied. ticketId={}, actorId={}, role={}", id, actor.getId(), actor.getRole());
            throw new TicketOperationForbiddenException(id);
        }
        User assignee=users.findById(request.userId()).orElseThrow(()->new UserNotFoundException(request.userId()));
        ticket.assignTo(assignee);
        notificationService.ticketAssigned(ticket,actor,assignee);
        log.info("Ticket assigned. ticketId={}, actorId={}, assigneeId={}", ticket.getId(), actor.getId(), assignee.getId());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse changeStatus(Long id,ChangeTicketStatusRequest request) {
        Ticket ticket=findForUpdate(id); User actor=currentUserProvider.get(); ensureStatusPermission(ticket,actor,request.status());
        TicketStatus previousStatus = ticket.getStatus();
        ticket.changeStatus(request.status()); notificationService.ticketUpdated(ticket,actor);
        log.info("Ticket status changed. ticketId={}, actorId={}, from={}, to={}", ticket.getId(), actor.getId(), previousStatus, request.status());
        return mapper.toResponse(ticket);
    }
    private Ticket find(Long id){return tickets.findDetailedById(id).orElseThrow(()->new TicketNotFoundException(id));}
    private Ticket findForUpdate(Long id){return tickets.findDetailedByIdForUpdate(id).orElseThrow(()->new TicketNotFoundException(id));}
    private void ensureOwnerOrAdmin(Ticket ticket,User actor){
        if(actor.getRole()!=Role.ADMIN && !ticket.getCreatedBy().getId().equals(actor.getId())) {
            log.warn("Ticket operation denied. ticketId={}, actorId={}, role={}", ticket.getId(), actor.getId(), actor.getRole());
            throw new TicketOperationForbiddenException(ticket.getId());
        }
    }
    private void ensureStatusPermission(Ticket ticket,User actor,com.essa.ticket_management.ticket.domain.TicketStatus target){
        boolean managerOrAdmin=actor.getRole()==Role.MANAGER||actor.getRole()==Role.ADMIN;
        boolean creator=ticket.getCreatedBy().getId().equals(actor.getId());
        boolean assignee=ticket.getAssignedTo()!=null&&ticket.getAssignedTo().getId().equals(actor.getId());
        boolean allowed=switch(ticket.getStatus()){
            case OPEN -> target==com.essa.ticket_management.ticket.domain.TicketStatus.IN_PROGRESS&&(managerOrAdmin||assignee);
            case IN_PROGRESS -> target==com.essa.ticket_management.ticket.domain.TicketStatus.RESOLVED&&(managerOrAdmin||assignee);
            case RESOLVED -> target==com.essa.ticket_management.ticket.domain.TicketStatus.CLOSED&&(managerOrAdmin||creator);
            case CLOSED -> false;
        };
        if(!allowed) {
            log.warn("Ticket status change denied. ticketId={}, actorId={}, role={}, from={}, to={}",
                    ticket.getId(), actor.getId(), actor.getRole(), ticket.getStatus(), target);
            throw new TicketOperationForbiddenException(ticket.getId());
        }
    }
}
