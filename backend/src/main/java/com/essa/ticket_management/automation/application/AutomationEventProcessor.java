package com.essa.ticket_management.automation.application;

import com.essa.ticket_management.automation.application.action.AutomationActionExecutor;
import com.essa.ticket_management.automation.application.condition.ConditionEvaluator;
import com.essa.ticket_management.automation.domain.*;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationEventRepository;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationExecutionLogRepository;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationRuleRepository;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Polls unprocessed {@link AutomationEvent} rows (transactional-outbox pattern, twin of
 * {@code OutboxPublisher}) and, for each one, evaluates every enabled rule registered for its
 * trigger type in priority order. One rule failing (bad condition JSON, an action step throwing)
 * is logged and does not stop the other rules or events in the batch.
 */
@Component
@RequiredArgsConstructor
public class AutomationEventProcessor {
    private static final Logger log = LoggerFactory.getLogger(AutomationEventProcessor.class);
    private static final int MAX_ERROR_MESSAGE_LENGTH = 1000;

    private final AutomationEventRepository events;
    private final AutomationRuleRepository rules;
    private final AutomationExecutionLogRepository executionLogs;
    private final ConditionEvaluator conditionEvaluator;
    private final AutomationActionExecutor actionExecutor;
    private final TicketRepository tickets;

    @Scheduled(fixedDelayString = "${app.automation.interval:2000}")
    @Transactional
    public void process() {
        var batch = events.findUnprocessedForUpdate(PageRequest.of(0, 50));
        if (batch.isEmpty()) return;
        for (var event : batch) {
            processEvent(event);
            event.markProcessed();
        }
        log.debug("Automation event batch processed. eventCount={}", batch.size());
    }

    private void processEvent(AutomationEvent event) {
        var matchingRules = rules.findByTriggerTypeAndEnabledTrueOrderByPriorityAsc(event.getTriggerType());
        for (var rule : matchingRules) {
            boolean matched;
            try {
                matched = conditionEvaluator.matches(rule.getConditions(), event.getPayload());
            } catch (RuntimeException exception) {
                log.error("Automation condition evaluation failed. ruleId={}, eventId={}", rule.getId(), event.getId(), exception);
                logExecution(rule, event, false, AutomationExecutionStatus.FAILED, exception.getMessage());
                continue;
            }
            if (!matched) {
                logExecution(rule, event, false, AutomationExecutionStatus.SKIPPED, null);
                continue;
            }
            try {
                Ticket ticket = tickets.findDetailedByIdForUpdate(event.getAggregateId())
                        .orElseThrow(() -> new IllegalStateException("Ticket no longer exists: " + event.getAggregateId()));
                actionExecutor.executeAll(rule.getActions(), ticket, rule.getCreatedBy());
                logExecution(rule, event, true, AutomationExecutionStatus.SUCCESS, null);
                log.info("Automation rule executed. ruleId={}, eventId={}, ticketId={}", rule.getId(), event.getId(), ticket.getId());
            } catch (RuntimeException exception) {
                log.error("Automation action execution failed. ruleId={}, eventId={}", rule.getId(), event.getId(), exception);
                logExecution(rule, event, true, AutomationExecutionStatus.FAILED, exception.getMessage());
            }
        }
    }

    private void logExecution(AutomationRule rule, AutomationEvent event, boolean matched,
                              AutomationExecutionStatus status, String errorMessage) {
        String truncated = errorMessage == null ? null
                : errorMessage.length() > MAX_ERROR_MESSAGE_LENGTH ? errorMessage.substring(0, MAX_ERROR_MESSAGE_LENGTH) : errorMessage;
        executionLogs.save(new AutomationExecutionLog(rule, event, matched, status, truncated));
    }
}
