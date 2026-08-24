package com.essa.ticket_management.ticket.infrastructure.persistence;

import com.essa.ticket_management.ticket.domain.Ticket;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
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

    // The paginated list overrides JpaSpecificationExecutor's default findAll: without this,
    // category/subcategory/createdBy are lazy and TicketMapper.toResponse touches all three per
    // row, turning one page of results into an N+1 query storm (see assignees' @BatchSize below
    // for why the assignees collection isn't joined here too — collection fetch + Pageable don't mix).
    @EntityGraph(attributePaths={"createdBy","category","subcategory"})
    @Override
    Page<Ticket> findAll(Specification<Ticket> spec, Pageable pageable);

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
