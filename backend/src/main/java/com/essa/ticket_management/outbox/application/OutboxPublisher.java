package com.essa.ticket_management.outbox.application;

import com.essa.ticket_management.notification.application.event.NotificationMessage;
import com.essa.ticket_management.notification.infrastructure.messaging.RabbitNotificationConfig;
import com.essa.ticket_management.outbox.infrastructure.OutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxEventRepository repository;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${app.outbox.interval:1000}")
    @Transactional
    public void publish() {
        var events = repository.findUnpublishedForUpdate(PageRequest.of(0, 50));
        if (!events.isEmpty()) log.debug("Publishing outbox batch. eventCount={}", events.size());
        for (var event : events) {
            try {
                var payload = objectMapper.readValue(event.getPayload(), NotificationMessage.class);
                rabbitTemplate.invoke(template -> {
                    template.convertAndSend(RabbitNotificationConfig.EXCHANGE, RabbitNotificationConfig.ROUTING_KEY, payload,
                            message -> {
                                message.getMessageProperties().setMessageId(event.getId().toString());
                                return message;
                            });
                    template.waitForConfirmsOrDie(5_000);
                    return null;
                });
                event.markPublished();
                log.debug("Outbox event published. eventId={}, eventType={}", event.getId(), event.getEventType());
            } catch (RuntimeException exception) {
                log.error("Outbox event could not be published. eventId={}, eventType={}", event.getId(), event.getEventType(), exception);
                throw exception;
            }
        }
    }
}
