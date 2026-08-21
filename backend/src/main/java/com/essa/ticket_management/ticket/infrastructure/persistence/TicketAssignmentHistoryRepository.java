package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.TicketAssignmentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TicketAssignmentHistoryRepository extends JpaRepository<TicketAssignmentHistory, Long> {
    Optional<TicketAssignmentHistory> findByTicketReferenceAndUser_IdAndUnassignedAtIsNull(Long ticketReference, UUID userId);
}
