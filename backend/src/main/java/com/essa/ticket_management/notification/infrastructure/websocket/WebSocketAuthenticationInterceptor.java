package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.auth.infrastructure.security.RedisTokenRevocationValidator;
import com.essa.ticket_management.user.domain.Role;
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

import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class WebSocketAuthenticationInterceptor implements ChannelInterceptor {
    private static final String NOTIFICATION_DESTINATION = "/user/queue/notifications";
    private static final Logger log = LoggerFactory.getLogger(WebSocketAuthenticationInterceptor.class);
    private final TokenService tokens;
    private final RedisTokenRevocationValidator revocation;
    private final WebSocketSessionSecurityRegistry sessions;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) return message;

        StompCommand command = accessor.getCommand();
        String sessionId = accessor.getSessionId();

        if (StompCommand.CONNECT.equals(command) || StompCommand.STOMP.equals(command)) {
            authenticateConnection(accessor, sessionId);
            return message;
        }
        if (StompCommand.DISCONNECT.equals(command)) {
            sessions.remove(sessionId);
            return message;
        }
        WebSocketSessionSecurityRegistry.SessionSecurity session = requireAllowedSession(sessionId);
        if (StompCommand.SUBSCRIBE.equals(command)) {
            authorizeSubscription(accessor, session);
            return message;
        }
        if (StompCommand.UNSUBSCRIBE.equals(command)) {
            session.removeSubscription(accessor.getSubscriptionId());
            return message;
        }

        log.warn("WebSocket command rejected. sessionId={}, command={}", sessionId, command);
        throw new MessagingException("WebSocket command is not allowed");
    }

    private void authenticateConnection(StompHeaderAccessor accessor, String sessionId) {
        if (sessionId == null || sessionId.isBlank()) throw new MessagingException("WebSocket session is required");
        String header = accessor.getFirstNativeHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ") || header.length() == 7) {
            throw rejection("missing_authorization", sessionId, null);
        }
        try {
            TokenService.TokenClaims claims = tokens.verify(header.substring(7).trim());
            Role role = Role.valueOf(claims.role());
            if (!revocation.isAllowed(claims.tokenId())) throw rejection("revoked_token", sessionId, claims.userId().toString());
            if (!sessions.register(sessionId, claims)) throw rejection("duplicate_connect", sessionId, claims.userId().toString());
            accessor.setUser(new UsernamePasswordAuthenticationToken(claims.userId().toString(), null,
                    List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))));
            log.debug("WebSocket user authenticated. sessionId={}, userId={}, role={}", sessionId, claims.userId(), role);
        } catch (MessagingException exception) {
            throw exception;
        } catch (RuntimeException exception) {
            throw rejection("invalid_token", sessionId, null);
        }
    }

    private void authorizeSubscription(StompHeaderAccessor accessor, WebSocketSessionSecurityRegistry.SessionSecurity session) {
        if (!NOTIFICATION_DESTINATION.equals(accessor.getDestination())) {
            throw rejection("invalid_destination", accessor.getSessionId(), session.claims().userId().toString());
        }
        String subscriptionId = accessor.getSubscriptionId();
        if (subscriptionId == null || subscriptionId.isBlank()) {
            throw rejection("missing_subscription_id", accessor.getSessionId(), session.claims().userId().toString());
        }
        if (!session.addNotificationSubscription(subscriptionId)) {
            throw rejection("subscription_limit", accessor.getSessionId(), session.claims().userId().toString());
        }
    }

    private WebSocketSessionSecurityRegistry.SessionSecurity requireAllowedSession(String sessionId) {
        WebSocketSessionSecurityRegistry.SessionSecurity session = sessions.get(sessionId);
        if (session == null) throw rejection("unauthenticated_session", sessionId, null);
        if (!isAllowed(session)) {
            sessions.remove(sessionId);
            throw rejection("expired_or_revoked_session", sessionId, session.claims().userId().toString());
        }
        return session;
    }

    private boolean isAllowed(WebSocketSessionSecurityRegistry.SessionSecurity session) {
        return session.claims().expiresAt().isAfter(Instant.now())
                && revocation.isAllowed(session.claims().tokenId());
    }

    private MessagingException rejection(String reason, String sessionId, String userId) {
        log.warn("WebSocket request rejected. reason={}, sessionId={}, userId={}", reason, sessionId, userId);
        return new MessagingException("WebSocket request is not allowed");
    }
}
