package com.essa.ticket_management.automation.infrastructure.persistence;

import com.essa.ticket_management.automation.domain.AutomationRule;
import com.essa.ticket_management.automation.domain.AutomationTriggerType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {
    List<AutomationRule> findByTriggerTypeAndEnabledTrueOrderByPriorityAsc(AutomationTriggerType triggerType);
}
