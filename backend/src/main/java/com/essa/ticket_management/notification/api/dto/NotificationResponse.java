package com.essa.ticket_management.notification.api.dto;
import com.essa.ticket_management.notification.domain.NotificationType; import java.time.Instant;
public record NotificationResponse(Long id,NotificationType type,String title,String message,Long ticketId,Long actorId,String actorName,boolean read,Instant createdAt){}
