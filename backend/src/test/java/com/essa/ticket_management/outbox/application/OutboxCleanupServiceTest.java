package com.essa.ticket_management.outbox.application;

import com.essa.ticket_management.outbox.infrastructure.OutboxEventRepository;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class OutboxCleanupServiceTest {

    private final OutboxEventRepository repository = mock(OutboxEventRepository.class);
    private final OutboxCleanupService service = new OutboxCleanupService(repository);

    @Test
    void deletesPublishedEventsBeforeThresholdInRequestedBatchSize() {
        Instant threshold = Instant.parse("2026-07-18T00:00:00Z");
        when(repository.deletePublishedBefore(threshold, 5000)).thenReturn(42);

        int deletedCount = service.deleteBatch(threshold, 5000);

        assertThat(deletedCount).isEqualTo(42);
        verify(repository).deletePublishedBefore(threshold, 5000);
    }

    @Test
    void rejectsNullThreshold() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.deleteBatch(null, 5000))
                .withMessage("Cleanup threshold cannot be null");
    }

    @Test
    void rejectsNonPositiveBatchSize() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> service.deleteBatch(Instant.now(), 0))
                .withMessage("Cleanup batch size must be greater than zero");
    }
}
