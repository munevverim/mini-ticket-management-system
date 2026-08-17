package com.essa.ticket_management.outbox.application;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class OutboxCleanupJob {

    private static final Logger log =
            LoggerFactory.getLogger(OutboxCleanupJob.class);

    private final OutboxCleanupService cleanupService;
    private final Clock clock;

    @Value("${app.outbox.cleanup.retention-days:30}")
    private long retentionDays;

    @Value("${app.outbox.cleanup.batch-size:5000}")
    private int batchSize;

    @Value("${app.outbox.cleanup.max-batches-per-run:20}")
    private int maxBatchesPerRun;

    @Scheduled(
            cron = "${app.outbox.cleanup.cron:0 0 3 * * *}",
            zone = "${app.outbox.cleanup.zone:UTC}"
    )
    public void cleanup() {

        if (retentionDays < 0 || batchSize <= 0 || maxBatchesPerRun <= 0) {
            log.error(
                    "Outbox cleanup skipped due to invalid configuration. retentionDays={}, batchSize={}, maxBatchesPerRun={}",
                    retentionDays,
                    batchSize,
                    maxBatchesPerRun
            );
            return;
        }

        Instant threshold = Instant.now(clock)
                .minus(retentionDays, ChronoUnit.DAYS);

        int totalDeleted = 0;

        for (int i = 0; i < maxBatchesPerRun; i++) {

            int deleted =
                    cleanupService.deleteBatch(threshold, batchSize);

            totalDeleted += deleted;

            if (deleted < batchSize) {
                break;
            }
        }

        if (totalDeleted > 0) {
            log.info(
                    "Outbox cleanup completed. deletedCount={}, threshold={}",
                    totalDeleted,
                    threshold
            );
        }
    }
}
