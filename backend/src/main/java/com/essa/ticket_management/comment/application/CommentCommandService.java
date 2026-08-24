package com.essa.ticket_management.comment.application;

import com.essa.ticket_management.comment.api.dto.*;
import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.automation.application.AutomationEventRecorder;
import com.essa.ticket_management.automation.domain.AutomationTriggerType;
import com.essa.ticket_management.ticket.application.*;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service @RequiredArgsConstructor
public class CommentCommandService {
    private static final Logger log=LoggerFactory.getLogger(CommentCommandService.class);
    private final CommentRepository comments; private final TicketRepository tickets;
    private final CurrentUserProvider currentUserProvider; private final CommentMapper mapper;
    private final TicketAccessPolicy accessPolicy; private final NotificationService notificationService;
    private final TicketHistoryService historyService;
    private final AutomationEventRecorder automationEvents;
    @Transactional
    public CommentResponse create(Long ticketId,CreateCommentRequest request){
        var ticket=tickets.findDetailedById(ticketId).orElseThrow(()->new TicketNotFoundException(ticketId));
        var actor=currentUserProvider.get(); accessPolicy.requireComment(ticket,actor);
        var comment=comments.save(new Comment(ticket,actor,request.message().trim()));
        historyService.record(ticket, actor, com.essa.ticket_management.ticket.domain.TicketHistoryEventType.COMMENT_ADDED,
                null, request.message().trim());
        notificationService.commentAdded(ticket,actor);
        automationEvents.record(ticket, AutomationTriggerType.COMMENT_ADDED, actor);
        log.info("Comment created. commentId={}, ticketId={}, actorId={}",comment.getId(),ticketId,actor.getId());
        return mapper.toResponse(comment);
    }
}
