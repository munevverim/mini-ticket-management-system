package com.essa.ticket_management.notification.application.event;
import com.essa.ticket_management.notification.api.dto.NotificationResponse;
public record NotificationMessage(Long recipientId,NotificationResponse notification){}
