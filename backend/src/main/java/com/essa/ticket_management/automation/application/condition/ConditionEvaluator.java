package com.essa.ticket_management.automation.application.condition;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;

/**
 * Evaluates a rule's stored condition tree against an automation event's flat string payload.
 * A rule with an empty condition tree (no all/any/field) always matches — that's how a trigger-only
 * rule ("run on every ticket creation") is expressed.
 */
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {
    private final ObjectMapper objectMapper;

    public boolean matches(String conditionsJson, String payloadJson) {
        ConditionNode root = objectMapper.readValue(conditionsJson, ConditionNode.class);
        Map<String, String> payload = objectMapper.readValue(payloadJson, new TypeReference<Map<String, String>>() {});
        return evaluate(root, payload);
    }

    private boolean evaluate(ConditionNode node, Map<String, String> payload) {
        if (node == null) return true;
        if (node.all() != null) return node.all().stream().allMatch(child -> evaluate(child, payload));
        if (node.any() != null) return node.any().stream().anyMatch(child -> evaluate(child, payload));
        if (node.field() == null) return true;
        return evaluateLeaf(node, payload);
    }

    private boolean evaluateLeaf(ConditionNode node, Map<String, String> payload) {
        String actual = payload.get(node.field());
        return switch (node.op()) {
            case EQUALS -> Objects.equals(actual, node.value());
            case NOT_EQUALS -> !Objects.equals(actual, node.value());
            case IN -> actual != null && node.value() != null
                    && java.util.Arrays.stream(node.value().split(",")).map(String::trim).anyMatch(actual::equals);
            case CONTAINS -> actual != null && node.value() != null
                    && actual.toLowerCase(Locale.ROOT).contains(node.value().toLowerCase(Locale.ROOT));
            case GREATER_THAN -> compareNumeric(actual, node.value()) > 0;
            case LESS_THAN -> compareNumeric(actual, node.value()) < 0;
        };
    }

    private int compareNumeric(String actual, String expected) {
        if (actual == null || expected == null) return 0;
        try {
            return Double.compare(Double.parseDouble(actual), Double.parseDouble(expected));
        } catch (NumberFormatException exception) {
            return actual.compareTo(expected);
        }
    }
}
