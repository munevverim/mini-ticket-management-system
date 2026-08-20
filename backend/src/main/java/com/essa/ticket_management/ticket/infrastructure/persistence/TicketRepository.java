package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.Ticket;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
import java.util.UUID;
import com.essa.ticket_management.ticket.domain.*;
public interface TicketRepository extends JpaRepository<Ticket,Long>, JpaSpecificationExecutor<Ticket> {
    @EntityGraph(attributePaths={"createdBy","assignees","category","subcategory"})
    @Query("select t from Ticket t where t.id=:id")
    Optional<Ticket> findDetailedById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths={"createdBy","assignees","category","subcategory"})
    @Query("select t from Ticket t where t.id=:id")
    Optional<Ticket> findDetailedByIdForUpdate(Long id);

    @Query("""
        select t.status, count(t) from Ticket t
        where (:search is null or lower(t.title) like lower(concat('%', :search, '%'))
               or lower(t.description) like lower(concat('%', :search, '%')))
          and (:status is null or t.status = :status)
          and (:priority is null or t.priority = :priority)
          and (:assignedTo is null or exists (select 1 from t.assignees a where a.id = :assignedTo))
          and (:createdBy is null or t.createdBy.id = :createdBy)
        group by t.status
        """)
    List<Object[]> countGroupedByStatus(String search, TicketStatus status, TicketPriority priority,
                                         UUID assignedTo, UUID createdBy);

    @Query("""
        select t.priority, count(t) from Ticket t
        where (:search is null or lower(t.title) like lower(concat('%', :search, '%'))
               or lower(t.description) like lower(concat('%', :search, '%')))
          and (:status is null or t.status = :status)
          and (:priority is null or t.priority = :priority)
          and (:assignedTo is null or exists (select 1 from t.assignees a where a.id = :assignedTo))
          and (:createdBy is null or t.createdBy.id = :createdBy)
        group by t.priority
        """)
    List<Object[]> countGroupedByPriority(String search, TicketStatus status, TicketPriority priority,
                                           UUID assignedTo, UUID createdBy);
}
