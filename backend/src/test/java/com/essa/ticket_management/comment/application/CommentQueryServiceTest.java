package com.essa.ticket_management.comment.application;
import com.essa.ticket_management.comment.api.dto.CommentResponse;
import com.essa.ticket_management.comment.domain.Comment;
import com.essa.ticket_management.comment.infrastructure.persistence.CommentRepository;
import com.essa.ticket_management.comment.mapper.CommentMapper;
import com.essa.ticket_management.ticket.application.exception.TicketNotFoundException;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.ticket.application.TicketAccessPolicy;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;
@ExtendWith(MockitoExtension.class)
class CommentQueryServiceTest {
 @Mock CommentRepository comments; @Mock TicketRepository tickets; @Mock CommentMapper mapper;
 @Mock CurrentUserProvider current; @Mock TicketAccessPolicy accessPolicy; @InjectMocks CommentQueryService service;
 @Test void returnsMappedCommentPage(){Pageable p=PageRequest.of(0,20); Comment c=mock(Comment.class); CommentResponse r=mock(CommentResponse.class);Ticket ticket=mock(Ticket.class);User user=mock(User.class);
  when(tickets.findDetailedById(1L)).thenReturn(java.util.Optional.of(ticket));when(current.get()).thenReturn(user);when(comments.findByTicketId(1L,p)).thenReturn(new PageImpl<>(List.of(c),p,1));when(mapper.toResponse(c)).thenReturn(r);
  assertEquals(List.of(r),service.getComments(1L,p).content());verify(accessPolicy).requireView(ticket,user);}
 @Test void rejectsUnknownTicket(){when(tickets.findDetailedById(99L)).thenReturn(java.util.Optional.empty());assertThrows(TicketNotFoundException.class,()->service.getComments(99L,Pageable.unpaged()));}
}
