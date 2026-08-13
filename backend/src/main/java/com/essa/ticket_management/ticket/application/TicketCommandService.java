package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.ticket.mapper.TicketMapper;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
@RequiredArgsConstructor
public class TicketCommandService {
    private static final Logger log=LoggerFactory.getLogger(TicketCommandService.class);
    private final TicketRepository tickets;
    private final UserRepository users;
    private final CurrentUserProvider currentUserProvider;
    private final TicketMapper mapper;

    @Transactional
    public TicketResponse create(CreateTicketRequest request) {
        User actor=currentUserProvider.get();
        Ticket ticket=tickets.save(new Ticket(request.title().trim(),request.description().trim(),request.priority(),actor));
        if(ticket.getPriority().requiresAttentionLog())
            log.warn("High-priority ticket created. ticketId={}, priority={}, createdBy={}",ticket.getId(),ticket.getPriority(),actor.getId());
        return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse update(Long id,UpdateTicketRequest request) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); ensureOwnerOrAdmin(ticket,actor);
        ticket.update(request.title().trim(),request.description().trim(),request.priority()); return mapper.toResponse(ticket);
    }
    @Transactional
    public void delete(Long id) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); ensureOwnerOrAdmin(ticket,actor); ticket.ensureEditable(); tickets.delete(ticket);
    }
    @Transactional
    public TicketResponse assign(Long id,AssignTicketRequest request) {
        Ticket ticket=find(id); User actor=currentUserProvider.get();
        if(actor.getRole()!=Role.MANAGER && actor.getRole()!=Role.ADMIN) throw new TicketOperationForbiddenException(id);
        User assignee=users.findById(request.userId()).orElseThrow(()->new UserNotFoundException(request.userId()));
        ticket.assignTo(assignee); return mapper.toResponse(ticket);
    }
    @Transactional
    public TicketResponse changeStatus(Long id,ChangeTicketStatusRequest request) {
        Ticket ticket=find(id); User actor=currentUserProvider.get(); ensureOwnerOrAdmin(ticket,actor);
        ticket.changeStatus(request.status()); return mapper.toResponse(ticket);
    }
    private Ticket find(Long id){return tickets.findDetailedById(id).orElseThrow(()->new TicketNotFoundException(id));}
    private void ensureOwnerOrAdmin(Ticket ticket,User actor){
        if(actor.getRole()!=Role.ADMIN && !ticket.getCreatedBy().getId().equals(actor.getId())) throw new TicketOperationForbiddenException(ticket.getId());
    }
}
