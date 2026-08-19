package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.api.dto.SubtaskHistoryResponse;
import com.essa.ticket_management.ticket.api.dto.TicketUserResponse;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskHistoryRepository;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SubtaskHistoryService {
    private final SubtaskHistoryRepository history;
    private final Clock clock;

    public void record(Subtask subtask, User actor, SubtaskHistoryEventType type, String oldValue, String newValue) {
        history.save(new SubtaskHistory(subtask, actor, type, trim(oldValue), trim(newValue), clock.instant()));
    }

    public void recordStatusChange(Subtask subtask, User actor, SubtaskStatus previous) {
        SubtaskHistoryEventType type = switch (subtask.getStatus()) {
            case COMPLETED -> SubtaskHistoryEventType.COMPLETED;
            case CANCELLED -> SubtaskHistoryEventType.CANCELLED;
            default -> previous == SubtaskStatus.COMPLETED
                    ? SubtaskHistoryEventType.REOPENED : SubtaskHistoryEventType.STATUS_CHANGED;
        };
        record(subtask, actor, type, previous.name(), subtask.getStatus().name());
    }

    @Transactional(readOnly = true)
    public List<SubtaskHistoryResponse> list(Long subtaskId) {
        return history.findBySubtaskReferenceOrderByOccurredAtAscIdAsc(subtaskId).stream()
                .map(item -> new SubtaskHistoryResponse(item.getId(), item.getEventType(), toUser(item.getActor()),
                        item.getOldValue(), item.getNewValue(), item.getOccurredAt()))
                .toList();
    }

    private TicketUserResponse toUser(User user) {
        return user == null ? null : new TicketUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail());
    }

    private String trim(String value) {
        return value == null || value.length() <= 1000 ? value : value.substring(0, 1000);
    }
}
