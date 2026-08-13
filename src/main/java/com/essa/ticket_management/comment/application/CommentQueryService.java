package com.essa.ticket_management.comment.application;

import com.essa.ticket_management.comment.api.dto.CommentResponse;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class CommentQueryService {
    private final CommentRepository comments; private final TicketRepository tickets; private final CommentMapper mapper;
    @Transactional(readOnly=true)
    public PageResponse<CommentResponse> getComments(Long ticketId,Pageable pageable){
        if(!tickets.existsById(ticketId)) throw new TicketNotFoundException(ticketId);
        return PageResponse.from(comments.findByTicketId(ticketId,pageable).map(mapper::toResponse));
    }
}
