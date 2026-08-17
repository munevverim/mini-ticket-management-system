package com.essa.ticket_management.outbox.application;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxCleanupJobTest {

    private final OutboxCleanupService cleanupService = mock(OutboxCleanupService.class);
    private final Clock clock = Clock.fixed(
            Instant.parse("2026-08-17T10:00:00Z"),
            ZoneOffset.UTC
    );

    @Test
    void deletesUntilLastPartialBatch() {
        OutboxCleanupJob job = configuredJob(30, 100, 5);
        Instant threshold = Instant.parse("2026-07-18T10:00:00Z");
        when(cleanupService.deleteBatch(threshold, 100)).thenReturn(100, 25);

        job.cleanup();

        verify(cleanupService, org.mockito.Mockito.times(2)).deleteBatch(threshold, 100);
    }

    @Test
    void stopsAtConfiguredMaximumBatchCount() {
        OutboxCleanupJob job = configuredJob(30, 100, 2);
        Instant threshold = Instant.parse("2026-07-18T10:00:00Z");
        when(cleanupService.deleteBatch(threshold, 100)).thenReturn(100);

        job.cleanup();

        verify(cleanupService, org.mockito.Mockito.times(2)).deleteBatch(threshold, 100);
    }

    @Test
    void skipsCleanupWhenConfigurationIsInvalid() {
        OutboxCleanupJob job = configuredJob(30, 0, 5);

        job.cleanup();

        verify(cleanupService, never()).deleteBatch(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.anyInt());
    }

    private OutboxCleanupJob configuredJob(long retentionDays, int batchSize, int maxBatchesPerRun) {
        OutboxCleanupJob job = new OutboxCleanupJob(cleanupService, clock);
        ReflectionTestUtils.setField(job, "retentionDays", retentionDays);
        ReflectionTestUtils.setField(job, "batchSize", batchSize);
        ReflectionTestUtils.setField(job, "maxBatchesPerRun", maxBatchesPerRun);
        return job;
    }
}
