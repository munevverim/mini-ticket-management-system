package com.essa.ticket_management.notification.infrastructure.persistence;

import com.essa.ticket_management.notification.domain.Notification;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Page<Notification> findByRecipientIdOrderByCreatedAtDesc(UUID recipientId, Pageable pageable);

    long countByRecipientIdAndReadAtIsNull(UUID recipientId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Notification n
           set n.readAt = :readAt,
               n.updatedAt = :readAt
         where n.recipient.id = :recipientId
           and n.readAt is null
    """)
    int markAllAsRead(@Param("recipientId") UUID recipientId, @Param("readAt") Instant readAt);
}
