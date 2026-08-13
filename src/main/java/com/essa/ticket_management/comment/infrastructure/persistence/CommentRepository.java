package com.essa.ticket_management.comment.infrastructure.persistence;

import com.essa.ticket_management.comment.domain.Comment;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
public interface CommentRepository extends JpaRepository<Comment,Long> {
    @EntityGraph(attributePaths={"user","ticket"})
    Page<Comment> findByTicketId(Long ticketId,Pageable pageable);
}
