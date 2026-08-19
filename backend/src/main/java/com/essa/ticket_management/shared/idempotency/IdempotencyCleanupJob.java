package com.essa.ticket_management.shared.idempotency;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class IdempotencyCleanupJob {
    private static final Logger log = LoggerFactory.getLogger(IdempotencyCleanupJob.class);
    private final IdempotencyRecordRepository records;

    @Value("${app.idempotency.retention-days:7}")
    private long retentionDays;

    @Scheduled(cron = "${app.idempotency.cleanup-cron:0 0 4 * * *}", zone = "${app.idempotency.cleanup-zone:UTC}")
    @Transactional
    public void cleanup() {
        long deleted = records.deleteByCreatedAtBefore(Instant.now().minus(retentionDays, ChronoUnit.DAYS));
        if (deleted > 0) log.info("Expired idempotency records deleted. count={}", deleted);
    }
}
