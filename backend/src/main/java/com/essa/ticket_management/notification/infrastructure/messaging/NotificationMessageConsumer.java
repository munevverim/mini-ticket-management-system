package com.essa.ticket_management.notification.infrastructure.messaging;

import com.essa.ticket_management.notification.application.event.NotificationMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationMessageConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationMessageConsumer.class);
    private final SimpMessagingTemplate messagingTemplate;

    @RabbitListener(queues = RabbitNotificationConfig.QUEUE)
    public void consume(NotificationMessage message) {
        try {
            messagingTemplate.convertAndSendToUser(message.recipientId().toString(), "/queue/notifications", message.notification());
            log.debug("Notification delivered to WebSocket. notificationId={}, recipientId={}, type={}", message.notification().id(), message.recipientId(), message.notification().type());
        } catch (RuntimeException exception) {
            log.error("Notification could not be delivered to WebSocket. notificationId={}, recipientId={}", message.notification().id(), message.recipientId(), exception);
            throw exception;
        }
    }
}
