package com.essa.ticket_management.outbox.infrastructure;

import com.essa.ticket_management.outbox.domain.OutboxEvent;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select e
        from OutboxEvent e
        where e.publishedAt is null
        order by e.createdAt
    """)
    List<OutboxEvent> findUnpublishedForUpdate(Pageable pageable);

    @Modifying
    @Query(
            value = """
            delete from outbox_events
            where id in (
                select id
                from outbox_events
                where published_at is not null
                  and published_at < :threshold
                order by published_at, id
                limit :batchSize
                for update skip locked
            )
            """,
            nativeQuery = true
    )
    int deletePublishedBefore(
            @Param("threshold") Instant threshold,
            @Param("batchSize") int batchSize
    );
}
