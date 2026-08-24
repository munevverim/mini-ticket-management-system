package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.notification.application.NotificationService;
import com.essa.ticket_management.ticket.application.TicketHistoryService;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.domain.TicketHistoryEventType;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
class AddCommentAction implements AutomationAction {
    private final CommentRepository comments;
    private final TicketHistoryService historyService;
    private final NotificationService notificationService;

    @Override
    public ActionType type() { return ActionType.ADD_COMMENT; }

    @Override
    public void execute(Ticket ticket, ActionSpec spec, User systemActor) {
        String message = spec.requireParam("message");
        comments.save(new Comment(ticket, systemActor, message));
        historyService.record(ticket, systemActor, TicketHistoryEventType.COMMENT_ADDED, null, message);
        notificationService.commentAdded(ticket, systemActor);
    }
}
