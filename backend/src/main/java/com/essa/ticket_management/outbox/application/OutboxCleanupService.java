package com.essa.ticket_management.outbox.application;

import com.essa.ticket_management.outbox.infrastructure.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OutboxCleanupService {

    private final OutboxEventRepository outboxEventRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int deleteBatch(Instant threshold, int batchSize) {
        if (threshold == null) {
            throw new IllegalArgumentException("Cleanup threshold cannot be null");
        }
        if (batchSize <= 0) {
            throw new IllegalArgumentException("Cleanup batch size must be greater than zero");
        }

        return outboxEventRepository.deletePublishedBefore(threshold, batchSize);
    }
}

