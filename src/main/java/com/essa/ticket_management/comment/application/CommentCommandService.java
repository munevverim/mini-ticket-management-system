package com.essa.ticket_management.comment.application;

import com.essa.ticket_management.comment.api.dto.*;
import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service @RequiredArgsConstructor
public class CommentCommandService {
    private final CommentRepository comments; private final TicketRepository tickets;
    private final CurrentUserProvider currentUserProvider; private final CommentMapper mapper;
    @Transactional
    public CommentResponse create(Long ticketId,CreateCommentRequest request){
        var ticket=tickets.findDetailedById(ticketId).orElseThrow(()->new TicketNotFoundException(ticketId));
        ticket.ensureEditable();
        var comment=comments.save(new Comment(ticket,currentUserProvider.get(),request.message().trim()));
        return mapper.toResponse(comment);
    }
}
