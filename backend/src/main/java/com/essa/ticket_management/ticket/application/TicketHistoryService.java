package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.shared.util.TextUtils;
import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketHistoryRepository;
import com.essa.ticket_management.ticket.mapper.TicketUserMapper;
import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TicketHistoryService {
    private final TicketHistoryRepository history;
    private final Clock clock;
    private final EntityManager entityManager;

    public void record(Ticket ticket, User actor, TicketHistoryEventType type, String oldValue, String newValue) {
        record(ticket, actor, type, oldValue, newValue, null);
    }

    public void record(Ticket ticket, User actor, TicketHistoryEventType type,
                       String oldValue, String newValue, String details) {
        TicketHistory saved = history.save(new TicketHistory(ticket, actor, type, TextUtils.trim(oldValue, 1000),
                TextUtils.trim(newValue, 1000), TextUtils.trim(details, 1000), clock.instant()));
        // Detach immediately: the IDENTITY insert already ran, and staying managed would leave this
        // entity's `ticket` association in the persistence context for later flushes to re-validate.
        // If the caller goes on to delete `ticket` in the same transaction, Hibernate's
        // checkForTransientReferences pass then misreports it as an unsaved transient reference.
        entityManager.detach(saved);
    }

    public void recordReopen(Ticket ticket, User actor, String reason) {
        record(ticket, actor, TicketHistoryEventType.REOPENED,
                TicketStatus.CLOSED.name(), TicketStatus.OPEN.name(), reason);
    }

    @Transactional(readOnly = true)
    public List<TicketHistoryResponse> list(Ticket ticket) {
        return history.findByTicketIdOrderByOccurredAtAscIdAsc(ticket.getId()).stream()
                .map(item -> new TicketHistoryResponse(item.getId(), item.getEventType(),
                        TicketUserMapper.toUser(item.getActor()),
                        item.getOldValue(), item.getNewValue(), item.getDetails(), item.getOccurredAt()))
                .toList();
    }
}
