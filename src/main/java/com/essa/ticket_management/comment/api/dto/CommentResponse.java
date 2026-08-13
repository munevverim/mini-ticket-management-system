package com.essa.ticket_management.comment.api.dto;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import java.time.Instant;
public record CommentResponse(
        Long id,Long ticketId,TicketUserResponse user,String message,Instant createdAt) {}
