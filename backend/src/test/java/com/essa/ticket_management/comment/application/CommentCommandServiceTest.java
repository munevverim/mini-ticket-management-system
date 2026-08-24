package com.essa.ticket_management.comment.application;

import com.essa.ticket_management.comment.api.dto.*;
import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.ticket.application.TicketAccessPolicy;
import com.essa.ticket_management.ticket.application.TicketHistoryService;
import com.essa.ticket_management.ticket.application.exception.*;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;

@ExtendWith(MockitoExtension.class)
class CommentCommandServiceTest {
    @Mock CommentRepository comments; @Mock TicketRepository tickets; @Mock CurrentUserProvider current;
    @Mock CommentMapper mapper; @Mock TicketAccessPolicy accessPolicy; @Mock TicketHistoryService historyService;
    @Mock com.essa.ticket_management.notification.application.NotificationService notificationService;
    @Mock com.essa.ticket_management.automation.application.AutomationEventRecorder automationEvents;
    @InjectMocks CommentCommandService service;
    @Test void createsCommentForAuthenticatedUser(){
        Ticket ticket=mock(Ticket.class); User user=mock(User.class); CommentResponse response=mock(CommentResponse.class);
        when(tickets.findDetailedById(1L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(user);
        when(comments.save(any(Comment.class))).thenAnswer(i->i.getArgument(0)); when(mapper.toResponse(any())).thenReturn(response);
        assertSame(response,service.create(1L,new CreateCommentRequest("  message  ")));
        ArgumentCaptor<Comment> captor=ArgumentCaptor.forClass(Comment.class); verify(comments).save(captor.capture());
        assertSame(user,captor.getValue().getUser()); assertEquals("message",captor.getValue().getMessage());
        verify(accessPolicy).requireComment(ticket,user); verify(notificationService).commentAdded(ticket,user);
    }
    @Test void closedTicketCannotReceiveComment(){
        Ticket ticket=mock(Ticket.class); User user=mock(User.class); when(tickets.findDetailedById(1L)).thenReturn(Optional.of(ticket)); when(current.get()).thenReturn(user);
        doThrow(new TicketClosedException(1L)).when(accessPolicy).requireComment(ticket,user);
        assertThrows(TicketClosedException.class,()->service.create(1L,new CreateCommentRequest("message")));
        verifyNoInteractions(comments,notificationService);
    }
    @Test void unknownTicketReturnsNotFound(){
        when(tickets.findDetailedById(99L)).thenReturn(Optional.empty());
        assertThrows(TicketNotFoundException.class,()->service.create(99L,new CreateCommentRequest("message")));
    }
}
