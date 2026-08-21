package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.auth.infrastructure.security.RedisTokenRevocationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.MessageBuilder;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebSocketSecurityInterceptorTest {
    @Mock TokenService tokens;
    @Mock RedisTokenRevocationValidator revocation;
    private WebSocketSessionSecurityRegistry sessions;
    private WebSocketAuthenticationInterceptor inbound;
    private WebSocketOutboundSecurityInterceptor outbound;
    private TokenService.TokenClaims claims;

    @BeforeEach
    void setUp() {
        sessions = new WebSocketSessionSecurityRegistry();
        inbound = new WebSocketAuthenticationInterceptor(tokens, revocation, sessions);
        outbound = new WebSocketOutboundSecurityInterceptor(sessions, revocation);
        claims = new TokenService.TokenClaims(UUID.randomUUID(), "user@example.com", "USER", java.util.List.of(), "jti-1", Instant.now().plusSeconds(300));
    }

    @Test
    void authenticatesValidConnectFrame() {
        when(tokens.verify("valid-token")).thenReturn(claims);
        when(revocation.isAllowed("jti-1")).thenReturn(true);
        StompHeaderAccessor accessor = frame(StompCommand.CONNECT, "session-1");
        accessor.setNativeHeader("Authorization", "Bearer valid-token");

        inbound.preSend(message(accessor), null);

        assertNotNull(accessor.getUser());
        assertEquals(claims.userId().toString(), accessor.getUser().getName());
        assertNotNull(sessions.get("session-1"));
    }

    @Test
    void rejectsSubscriptionToAnotherDestination() {
        register("session-1");
        when(revocation.isAllowed("jti-1")).thenReturn(true);
        StompHeaderAccessor accessor = frame(StompCommand.SUBSCRIBE, "session-1");
        accessor.setDestination("/topic/all-notifications");
        accessor.setSubscriptionId("sub-1");

        assertThrows(MessagingException.class, () -> inbound.preSend(message(accessor), null));
    }

    @Test
    void permitsOnlyOneNotificationSubscriptionPerSession() {
        register("session-1");
        when(revocation.isAllowed("jti-1")).thenReturn(true);
        inbound.preSend(subscription("session-1", "sub-1"), null);

        assertThrows(MessagingException.class, () -> inbound.preSend(subscription("session-1", "sub-2"), null));
    }

    @Test
    void dropsOutboundNotificationAfterTokenIsRevoked() {
        register("session-1");
        when(revocation.isAllowed("jti-1")).thenReturn(false);
        StompHeaderAccessor accessor = frame(StompCommand.MESSAGE, "session-1");

        Message<?> result = outbound.preSend(message(accessor), null);

        assertNull(result);
        assertNull(sessions.get("session-1"));
    }

    private void register(String sessionId) {
        assertTrue(sessions.register(sessionId, claims));
    }

    private Message<byte[]> subscription(String sessionId, String subscriptionId) {
        StompHeaderAccessor accessor = frame(StompCommand.SUBSCRIBE, sessionId);
        accessor.setDestination("/user/queue/notifications");
        accessor.setSubscriptionId(subscriptionId);
        return message(accessor);
    }

    private StompHeaderAccessor frame(StompCommand command, String sessionId) {
        StompHeaderAccessor accessor = StompHeaderAccessor.create(command);
        accessor.setSessionId(sessionId);
        accessor.setLeaveMutable(true);
        return accessor;
    }

    private Message<byte[]> message(StompHeaderAccessor accessor) {
        return MessageBuilder.createMessage(new byte[0], accessor.getMessageHeaders());
    }
}
