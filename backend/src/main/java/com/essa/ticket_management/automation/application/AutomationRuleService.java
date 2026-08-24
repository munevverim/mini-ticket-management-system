package com.essa.ticket_management.automation.application;

import com.essa.ticket_management.automation.api.dto.*;
import com.essa.ticket_management.automation.application.action.ActionSpec;
import com.essa.ticket_management.automation.application.condition.ConditionNode;
import com.essa.ticket_management.automation.domain.AutomationExecutionLog;
import com.essa.ticket_management.automation.domain.AutomationRule;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationExecutionLogRepository;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationRuleRepository;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AutomationRuleService {
    private final AutomationRuleRepository rules;
    private final AutomationExecutionLogRepository executionLogs;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<AutomationRuleResponse> list() {
        return rules.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public AutomationRuleResponse get(Long id) {
        return toResponse(find(id));
    }

    @Transactional
    public AutomationRuleResponse create(CreateAutomationRuleRequest request) {
        User actor = currentUserProvider.get();
        AutomationRule rule = rules.save(new AutomationRule(request.name().trim(), trimToNull(request.description()),
                request.triggerType(), objectMapper.writeValueAsString(request.conditions()),
                objectMapper.writeValueAsString(request.actions()), request.priority(), actor));
        return toResponse(rule);
    }

    @Transactional
    public AutomationRuleResponse update(Long id, UpdateAutomationRuleRequest request) {
        AutomationRule rule = find(id);
        rule.update(request.name().trim(), trimToNull(request.description()), request.triggerType(),
                objectMapper.writeValueAsString(request.conditions()), objectMapper.writeValueAsString(request.actions()),
                request.priority());
        return toResponse(rule);
    }

    @Transactional
    public AutomationRuleResponse setEnabled(Long id, SetAutomationRuleEnabledRequest request) {
        AutomationRule rule = find(id);
        rule.setEnabled(request.enabled());
        return toResponse(rule);
    }

    @Transactional
    public void delete(Long id) {
        rules.delete(find(id));
    }

    @Transactional(readOnly = true)
    public List<AutomationExecutionLogResponse> logs(Long ruleId, int limit) {
        find(ruleId);
        return executionLogs.findByRule_IdOrderByExecutedAtDesc(ruleId, PageRequest.of(0, limit)).stream()
                .map(this::toLogResponse).toList();
    }

    private AutomationRule find(Long id) {
        return rules.findById(id).orElseThrow(() -> new AutomationRuleNotFoundException(id));
    }

    private AutomationRuleResponse toResponse(AutomationRule rule) {
        User createdBy = rule.getCreatedBy();
        return new AutomationRuleResponse(rule.getId(), rule.getName(), rule.getDescription(), rule.getTriggerType(),
                objectMapper.readValue(rule.getConditions(), ConditionNode.class),
                objectMapper.readValue(rule.getActions(), new TypeReference<List<ActionSpec>>() {}),
                rule.isEnabled(), rule.getPriority(),
                createdBy.getId(), createdBy.getName() + " " + createdBy.getSurname(),
                rule.getCreatedAt(), rule.getUpdatedAt());
    }

    private AutomationExecutionLogResponse toLogResponse(AutomationExecutionLog log) {
        return new AutomationExecutionLogResponse(log.getId(), log.getRule().getId(), log.getEvent().getId(),
                log.isMatched(), log.getStatus(), log.getErrorMessage(), log.getExecutedAt());
    }

    private String trimToNull(String value) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
