package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.auth.infrastructure.security.RedisTokenRevocationValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class WebSocketOutboundSecurityInterceptor implements ChannelInterceptor {
    private static final Logger log = LoggerFactory.getLogger(WebSocketOutboundSecurityInterceptor.class);
    private final WebSocketSessionSecurityRegistry sessions;
    private final RedisTokenRevocationValidator revocation;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || !StompCommand.MESSAGE.equals(accessor.getCommand())) return message;

        String sessionId = accessor.getSessionId();
        WebSocketSessionSecurityRegistry.SessionSecurity session = sessions.get(sessionId);
        boolean allowed = false;
        try {
            allowed = session != null
                    && session.claims().expiresAt().isAfter(Instant.now())
                    && revocation.isAllowed(session.claims().tokenId());
        } catch (RuntimeException exception) {
            log.error("WebSocket token status could not be checked; outbound message will be dropped. sessionId={}", sessionId, exception);
        }
        if (allowed) return message;

        sessions.remove(sessionId);
        log.warn("WebSocket outbound message dropped. sessionId={}, reason=expired_or_revoked_session", sessionId);
        return null;
    }
}
