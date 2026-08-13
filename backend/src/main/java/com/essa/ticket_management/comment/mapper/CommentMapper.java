package com.essa.ticket_management.comment.mapper;

import com.essa.ticket_management.comment.api.dto.CommentResponse;
import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import org.springframework.stereotype.Component;
@Component
public class CommentMapper {
    public CommentResponse toResponse(Comment c){var u=c.getUser();return new CommentResponse(c.getId(),c.getTicket().getId(),
            new TicketUserResponse(u.getId(),u.getName(),u.getSurname(),u.getEmail()),c.getMessage(),c.getCreatedAt());}
}
