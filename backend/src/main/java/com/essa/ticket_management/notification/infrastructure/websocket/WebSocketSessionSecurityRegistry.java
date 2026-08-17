package com.essa.ticket_management.notification.infrastructure.websocket;

import com.essa.ticket_management.auth.application.TokenService;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class WebSocketSessionSecurityRegistry {
    private final ConcurrentHashMap<String, SessionSecurity> sessions = new ConcurrentHashMap<>();

    public boolean register(String sessionId, TokenService.TokenClaims claims) {
        return sessions.putIfAbsent(sessionId, new SessionSecurity(claims)) == null;
    }

    public SessionSecurity get(String sessionId) {
        return sessions.get(sessionId);
    }

    public void remove(String sessionId) {
        if (sessionId != null) sessions.remove(sessionId);
    }

    public static final class SessionSecurity {
        private final TokenService.TokenClaims claims;
        private final Set<String> subscriptionIds = ConcurrentHashMap.newKeySet();

        private SessionSecurity(TokenService.TokenClaims claims) {
            this.claims = claims;
        }

        public TokenService.TokenClaims claims() {
            return claims;
        }

        public synchronized boolean addNotificationSubscription(String subscriptionId) {
            if (!subscriptionIds.isEmpty()) return false;
            return subscriptionIds.add(subscriptionId);
        }

        public void removeSubscription(String subscriptionId) {
            if (subscriptionId != null) subscriptionIds.remove(subscriptionId);
        }
    }
}
