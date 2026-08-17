package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.*;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.TicketHistoryRepository;
import com.essa.ticket_management.user.domain.User;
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

    public void record(Ticket ticket, User actor, TicketHistoryEventType type, String oldValue, String newValue) {
        history.save(new TicketHistory(ticket, actor, type, trim(oldValue), trim(newValue), clock.instant()));
    }

    @Transactional(readOnly = true)
    public List<TicketHistoryResponse> list(Ticket ticket) {
        return history.findByTicketIdOrderByOccurredAtAscIdAsc(ticket.getId()).stream()
                .map(item -> new TicketHistoryResponse(item.getId(), item.getEventType(),
                        new TicketUserResponse(item.getActor().getId(), item.getActor().getName(),
                                item.getActor().getSurname(), item.getActor().getEmail()),
                        item.getOldValue(), item.getNewValue(), item.getOccurredAt()))
                .toList();
    }

    private String trim(String value) {
        return value == null || value.length() <= 1000 ? value : value.substring(0, 1000);
    }
}
