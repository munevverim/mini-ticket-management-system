package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.shared.util.TextUtils;
import com.essa.ticket_management.ticket.api.dto.SubtaskHistoryResponse;
import com.essa.ticket_management.ticket.domain.*;
import com.essa.ticket_management.ticket.infrastructure.persistence.SubtaskHistoryRepository;
import com.essa.ticket_management.ticket.mapper.TicketUserMapper;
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
        history.save(new SubtaskHistory(subtask, actor, type, TextUtils.trim(oldValue, 1000), TextUtils.trim(newValue, 1000), clock.instant()));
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
                .map(item -> new SubtaskHistoryResponse(item.getId(), item.getEventType(), TicketUserMapper.toUser(item.getActor()),
                        item.getOldValue(), item.getNewValue(), item.getOccurredAt()))
                .toList();
    }
}
