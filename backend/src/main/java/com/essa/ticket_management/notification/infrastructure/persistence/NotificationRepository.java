package com.essa.ticket_management.notification.infrastructure.persistence;
import com.essa.ticket_management.notification.domain.Notification;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<Notification,Long>{Page<Notification> findByRecipientIdOrderByCreatedAtDesc(Long recipientId,Pageable pageable);long countByRecipientIdAndReadAtIsNull(Long recipientId);}
