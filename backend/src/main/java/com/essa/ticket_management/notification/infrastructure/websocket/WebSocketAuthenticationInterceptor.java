package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.auth.infrastructure.security.RedisTokenRevocationValidator;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class WebSocketAuthenticationInterceptor implements ChannelInterceptor {
    private static final String USER_NOTIFICATION_DESTINATION = "/user/queue/notifications";
    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthenticationInterceptor.class);
    private final TokenService tokens;
    private final RedisTokenRevocationValidator revocation;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        var accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            var header = accessor.getFirstNativeHeader("Authorization");
            if (header == null || !header.startsWith("Bearer ")) {
                log.warn("WebSocket connection rejected. reason=missing_authorization");
                throw new MessagingException("Authentication required");
            }
            var claims = tokens.verify(header.substring(7));
            if (!revocation.isAllowed(claims.tokenId())) {
                log.warn("WebSocket connection rejected. reason=revoked_token, userId={}", claims.userId());
                throw new MessagingException("Token revoked");
            }
            accessor.setUser(new UsernamePasswordAuthenticationToken(claims.userId().toString(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + claims.role()))));
            log.debug("WebSocket user authenticated. userId={}, role={}", claims.userId(), claims.role());
        }

        if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())
                && !USER_NOTIFICATION_DESTINATION.equals(accessor.getDestination())) {
            log.warn("WebSocket subscription rejected. user={}, destination={}", accessor.getUser(), accessor.getDestination());
            throw new MessagingException("Subscription is not allowed");
        }
        if (StompCommand.SEND.equals(accessor.getCommand())) {
            log.warn("WebSocket client message rejected. user={}, destination={}", accessor.getUser(), accessor.getDestination());
            throw new MessagingException("Client messages are not allowed");
        }
        return message;
    }
}
