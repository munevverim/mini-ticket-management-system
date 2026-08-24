package com.essa.ticket_management.automation.application.action;

import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class AutomationActionExecutor {
    private final Map<ActionType, AutomationAction> actionsByType;
    private final ObjectMapper objectMapper;

    public AutomationActionExecutor(List<AutomationAction> actions, ObjectMapper objectMapper) {
        this.actionsByType = actions.stream().collect(Collectors.toMap(AutomationAction::type, Function.identity()));
        this.objectMapper = objectMapper;
    }

    /** Runs the rule's action list in order; a step failing part-way through leaves earlier steps' effects in place. */
    public void executeAll(String actionsJson, Ticket ticket, User systemActor) {
        List<ActionSpec> specs = objectMapper.readValue(actionsJson, new TypeReference<List<ActionSpec>>() {});
        for (ActionSpec spec : specs) {
            AutomationAction action = actionsByType.get(spec.type());
            if (action == null) throw new IllegalStateException("No handler registered for action type " + spec.type());
            action.execute(ticket, spec, systemActor);
        }
    }
}
