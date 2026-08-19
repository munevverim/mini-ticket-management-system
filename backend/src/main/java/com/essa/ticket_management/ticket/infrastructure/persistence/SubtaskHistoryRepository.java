package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.SubtaskHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubtaskHistoryRepository extends JpaRepository<SubtaskHistory, Long> {
    @EntityGraph(attributePaths = "actor")
    List<SubtaskHistory> findBySubtaskReferenceOrderByOccurredAtAscIdAsc(Long subtaskId);
}
