package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.TicketHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TicketHistoryRepository extends JpaRepository<TicketHistory, Long> {
    @EntityGraph(attributePaths = "actor")
    List<TicketHistory> findByTicketIdOrderByOccurredAtAscIdAsc(Long ticketId);
}
