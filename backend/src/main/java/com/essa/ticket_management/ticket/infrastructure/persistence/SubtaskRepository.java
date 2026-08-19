package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.Subtask;
import com.essa.ticket_management.ticket.domain.SubtaskStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface SubtaskRepository extends JpaRepository<Subtask, Long> {
    @EntityGraph(attributePaths = {"ticket", "createdBy", "assignedTo"})
    List<Subtask> findAllByTicketIdOrderByCreatedAtAscIdAsc(Long ticketId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"ticket", "ticket.createdBy", "ticket.assignedTo", "createdBy", "assignedTo"})
    @Query("select s from Subtask s where s.id = :id")
    Optional<Subtask> findDetailedByIdForUpdate(Long id);

    boolean existsByTicketIdAndStatusIn(Long ticketId, Collection<SubtaskStatus> statuses);
}
