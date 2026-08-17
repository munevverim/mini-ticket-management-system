package com.essa.ticket_management.comment.application;

import com.essa.ticket_management.comment.api.dto.CommentResponse;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.ticket.application.*;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class CommentQueryService {
    private final CommentRepository comments; private final TicketRepository tickets; private final CommentMapper mapper;
    private final CurrentUserProvider currentUserProvider; private final TicketAccessPolicy accessPolicy;
    @Transactional(readOnly=true)
    public PageResponse<CommentResponse> getComments(Long ticketId,Pageable pageable){
        var ticket=tickets.findDetailedById(ticketId).orElseThrow(()->new TicketNotFoundException(ticketId));
        accessPolicy.requireView(ticket,currentUserProvider.get());
        return PageResponse.from(comments.findByTicketId(ticketId,pageable).map(mapper::toResponse));
    }
}
