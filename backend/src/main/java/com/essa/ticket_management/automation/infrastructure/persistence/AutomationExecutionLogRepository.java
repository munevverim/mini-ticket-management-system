package com.essa.ticket_management.automation.infrastructure.persistence;

import com.essa.ticket_management.automation.domain.AutomationExecutionLog;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutomationExecutionLogRepository extends JpaRepository<AutomationExecutionLog, Long> {
    List<AutomationExecutionLog> findByRule_IdOrderByExecutedAtDesc(Long ruleId, Pageable pageable);
}
