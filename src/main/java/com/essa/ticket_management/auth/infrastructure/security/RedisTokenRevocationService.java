package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.TokenRevocationService;
import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.auth.application.exception.TokenRevocationUnavailableException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class RedisTokenRevocationService implements TokenRevocationService {
    private static final Logger log = LoggerFactory.getLogger(RedisTokenRevocationService.class);
    private static final String KEY_PREFIX = "auth:revoked:access:";
    private final StringRedisTemplate redisTemplate;

    @Override
    public void revoke(TokenService.TokenClaims claims) {
        Duration remainingLifetime = Duration.between(Instant.now(), claims.expiresAt());
        if (remainingLifetime.isPositive()) {
            try {
                redisTemplate.opsForValue().set(KEY_PREFIX + claims.tokenId(), "revoked", remainingLifetime);
            } catch (DataAccessException exception) {
                log.error("Access-token revocation could not be stored. jti={}, userId={}",
                        claims.tokenId(), claims.userId(), exception);
                throw new TokenRevocationUnavailableException();
            }
        }
    }

    @Override
    public boolean isRevoked(String tokenId) {
        try {
            return Boolean.TRUE.equals(redisTemplate.hasKey(KEY_PREFIX + tokenId));
        } catch (DataAccessException exception) {
            log.error("Access-token revocation status could not be checked. jti={}", tokenId, exception);
            throw new TokenRevocationUnavailableException();
        }
    }
}
