package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.TokenService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.*;
import org.springframework.data.redis.RedisConnectionFailureException;
import com.essa.ticket_management.auth.application.exception.TokenRevocationUnavailableException;

import java.time.Instant;
import java.time.Duration;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisTokenRevocationServiceTest {
    @Mock StringRedisTemplate redisTemplate;
    @Mock ValueOperations<String, String> values;
    @InjectMocks RedisTokenRevocationService service;

    @Test
    void storesTokenIdWithRemainingTokenLifetime() {
        when(redisTemplate.opsForValue()).thenReturn(values);
        var claims = new TokenService.TokenClaims(UUID.randomUUID(), "user@example.com", "USER", java.util.List.of(), "jti-123",
                Instant.now().plusSeconds(600));

        service.revoke(claims);

        verify(values).set(eq("auth:revoked:access:jti-123"), eq("revoked"),
                ArgumentMatchers.<Duration>argThat(Duration::isPositive));
    }

    @Test
    void reportsWhetherTokenIdIsRevoked() {
        when(redisTemplate.hasKey("auth:revoked:access:jti-123")).thenReturn(true);
        assertTrue(service.isRevoked("jti-123"));
    }

    @Test
    void convertsRedisWriteFailureToServiceUnavailable() {
        when(redisTemplate.opsForValue()).thenReturn(values);
        doThrow(new RedisConnectionFailureException("redis unavailable"))
                .when(values).set(anyString(), anyString(), ArgumentMatchers.<Duration>any());
        var claims = new TokenService.TokenClaims(UUID.randomUUID(), "user@example.com", "USER", java.util.List.of(), "jti-123",
                Instant.now().plusSeconds(600));

        assertThrows(TokenRevocationUnavailableException.class, () -> service.revoke(claims));
    }

    @Test
    void failsClosedWhenRedisCannotCheckDenylist() {
        when(redisTemplate.hasKey(anyString()))
                .thenThrow(new RedisConnectionFailureException("redis unavailable"));

        assertThrows(TokenRevocationUnavailableException.class, () -> service.isRevoked("jti-123"));
    }
}
