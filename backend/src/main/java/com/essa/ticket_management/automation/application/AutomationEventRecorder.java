package com.essa.ticket_management.automation.application;

import com.essa.ticket_management.automation.domain.AutomationEvent;
import com.essa.ticket_management.automation.domain.AutomationTriggerType;
import com.essa.ticket_management.automation.infrastructure.persistence.AutomationEventRepository;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Called from the same transaction as a ticket mutation (mirrors how NotificationService writes to
 * the outbox alongside the notification row) so a committed ticket change and its automation event
 * are never observed out of sync by {@code AutomationEventProcessor}.
 */
@Component
@RequiredArgsConstructor
public class AutomationEventRecorder {
    private final AutomationEventRepository events;
    private final ObjectMapper objectMapper;

    public void record(Ticket ticket, AutomationTriggerType triggerType, User actor) {
        Map<String, String> payload = new LinkedHashMap<>();
        payload.put("ticketId", String.valueOf(ticket.getId()));
        payload.put("title", ticket.getTitle());
        payload.put("priority", ticket.getPriority().name());
        payload.put("status", ticket.getStatus().name());
        payload.put("categoryId", String.valueOf(ticket.getCategory().getId()));
        payload.put("categoryName", ticket.getCategory().getName());
        payload.put("subcategoryId", String.valueOf(ticket.getSubcategory().getId()));
        payload.put("subcategoryName", ticket.getSubcategory().getName());
        payload.put("assigneeCount", String.valueOf(ticket.getAssignees().size()));
        payload.put("createdById", String.valueOf(ticket.getCreatedBy().getId()));
        payload.put("actorId", actor == null ? null : String.valueOf(actor.getId()));
        events.save(new AutomationEvent("TICKET", ticket.getId(), triggerType, objectMapper.writeValueAsString(payload)));
    }
}
