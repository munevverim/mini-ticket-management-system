package com.essa.ticket_management.automation.infrastructure.persistence;

import com.essa.ticket_management.automation.domain.AutomationEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface AutomationEventRepository extends JpaRepository<AutomationEvent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select e
        from AutomationEvent e
        where e.processedAt is null
        order by e.createdAt
    """)
    List<AutomationEvent> findUnprocessedForUpdate(Pageable pageable);
}
