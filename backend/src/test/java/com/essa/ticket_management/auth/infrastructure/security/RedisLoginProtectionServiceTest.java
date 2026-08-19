package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.exception.LoginRateLimitExceededException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisLoginProtectionServiceTest {
    @Mock StringRedisTemplate redisTemplate;
    @Mock LoginIdentityHasher hasher;
    @Mock ValueOperations<String, String> values;
    @InjectMocks RedisLoginProtectionService service;

    @BeforeEach
    void configure() {
        ReflectionTestUtils.setField(service, "accountMaxAttempts", 5);
        ReflectionTestUtils.setField(service, "accountWindow", Duration.ofMinutes(15));
        ReflectionTestUtils.setField(service, "accountInitialBlock", Duration.ofSeconds(30));
        ReflectionTestUtils.setField(service, "accountMaxBlock", Duration.ofMinutes(15));
        ReflectionTestUtils.setField(service, "ipMaxAttempts", 20);
        ReflectionTestUtils.setField(service, "ipWindow", Duration.ofMinutes(1));
        ReflectionTestUtils.setField(service, "ipBlock", Duration.ofMinutes(1));
        lenient().when(hasher.hash(anyString())).thenReturn("hash");
    }

    @Test
    void rejectsRequestWithLongestRemainingBlockTtl() {
        when(redisTemplate.getExpire(contains("account"), eq(TimeUnit.MILLISECONDS))).thenReturn(30_100L);
        when(redisTemplate.getExpire(contains(":ip:"), eq(TimeUnit.MILLISECONDS))).thenReturn(60_100L);

        LoginRateLimitExceededException exception = assertThrows(LoginRateLimitExceededException.class,
                () -> service.requireAllowed("user@example.com", "127.0.0.1"));

        assertEquals(61, exception.getRetryAfterSeconds());
    }

    @Test
    @SuppressWarnings("unchecked")
    void blocksAccountWhenFailureThresholdIsReached() {
        when(redisTemplate.execute(any(RedisScript.class), anyList(), any(Object[].class)))
                .thenReturn(5L, 10L);
        when(redisTemplate.opsForValue()).thenReturn(values);

        service.recordFailure("user@example.com", "127.0.0.1");

        verify(values).set(contains("block:account"), eq("blocked"), eq(Duration.ofSeconds(30)));
        verify(values, never()).set(contains("block:ip"), anyString(), any(Duration.class));
    }

    @Test
    void clearsOnlyAccountKeysAfterSuccessfulLogin() {
        service.recordSuccess("user@example.com");

        verify(redisTemplate).delete(argThat((List<String> keys) ->
                keys.size() == 2 && keys.stream().allMatch(key -> key.contains(":account:"))));
    }
}
