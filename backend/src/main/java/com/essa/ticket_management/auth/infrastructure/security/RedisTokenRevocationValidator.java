package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.TokenRevocationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RedisTokenRevocationValidator {
    private final TokenRevocationService tokenRevocationService;

    public boolean isAllowed(String tokenId) {
        return !tokenRevocationService.isRevoked(tokenId);
    }
}
