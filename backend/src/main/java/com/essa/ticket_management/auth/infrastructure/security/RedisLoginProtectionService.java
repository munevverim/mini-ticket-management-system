package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.LoginProtectionService;
import com.essa.ticket_management.auth.application.exception.LoginRateLimitExceededException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisLoginProtectionService implements LoginProtectionService {
    private static final Logger log = LoggerFactory.getLogger(RedisLoginProtectionService.class);
    private static final DefaultRedisScript<Long> INCREMENT_WITH_TTL = new DefaultRedisScript<>("""
            local count = redis.call('INCR', KEYS[1])
            if count == 1 then
                redis.call('PEXPIRE', KEYS[1], ARGV[1])
            end
            return count
            """, Long.class);

    private final StringRedisTemplate redisTemplate;
    private final LoginIdentityHasher hasher;

    @Value("${security.login-protection.account.max-attempts:5}") private int accountMaxAttempts;
    @Value("${security.login-protection.account.window:15m}") private Duration accountWindow;
    @Value("${security.login-protection.account.initial-block:30s}") private Duration accountInitialBlock;
    @Value("${security.login-protection.account.max-block:15m}") private Duration accountMaxBlock;
    @Value("${security.login-protection.ip.max-attempts:20}") private int ipMaxAttempts;
    @Value("${security.login-protection.ip.window:1m}") private Duration ipWindow;
    @Value("${security.login-protection.ip.block:1m}") private Duration ipBlock;

    @Override
    public void requireAllowed(String email, String clientIp) {
        try {
            long accountTtl = remainingSeconds(accountBlockKey(email));
            long ipTtl = remainingSeconds(ipBlockKey(clientIp));
            long retryAfter = Math.max(accountTtl, ipTtl);
            if (retryAfter > 0) throw new LoginRateLimitExceededException(retryAfter);
        } catch (DataAccessException exception) {
            log.error("Login rate-limit check unavailable; allowing request. ipHash={}", hasher.hash(clientIp), exception);
        }
    }

    @Override
    public void recordFailure(String email, String clientIp) {
        try {
            long accountAttempts = increment(accountFailureKey(email), accountWindow);
            long ipAttempts = increment(ipFailureKey(clientIp), ipWindow);
            if (accountAttempts >= accountMaxAttempts) {
                redisTemplate.opsForValue().set(accountBlockKey(email), "blocked", accountBlockDuration(accountAttempts));
            }
            if (ipAttempts >= ipMaxAttempts) {
                redisTemplate.opsForValue().set(ipBlockKey(clientIp), "blocked", ipBlock);
            }
        } catch (DataAccessException exception) {
            log.error("Login failure could not be recorded; allowing fail-open behavior. ipHash={}", hasher.hash(clientIp), exception);
        }
    }

    @Override
    public void recordSuccess(String email) {
        try {
            redisTemplate.delete(List.of(accountFailureKey(email), accountBlockKey(email)));
        } catch (DataAccessException exception) {
            log.error("Login failure state could not be cleared after successful authentication", exception);
        }
    }

    private long increment(String key, Duration window) {
        Long count = redisTemplate.execute(INCREMENT_WITH_TTL, List.of(key), String.valueOf(window.toMillis()));
        return count == null ? 0 : count;
    }

    private long remainingSeconds(String key) {
        Long ttl = redisTemplate.getExpire(key, TimeUnit.MILLISECONDS);
        return ttl == null || ttl <= 0 ? 0 : Math.max(1, (ttl + 999) / 1000);
    }

    private Duration accountBlockDuration(long attempts) {
        int exponent = (int) Math.min(20, Math.max(0, attempts - accountMaxAttempts));
        long multiplier = 1L << exponent;
        long millis = Math.min(accountMaxBlock.toMillis(), accountInitialBlock.toMillis() * multiplier);
        return Duration.ofMillis(millis);
    }

    private String accountFailureKey(String email) { return "auth:login:fail:account:" + hasher.hash(normalizeEmail(email)); }
    private String accountBlockKey(String email) { return "auth:login:block:account:" + hasher.hash(normalizeEmail(email)); }
    private String ipFailureKey(String ip) { return "auth:login:fail:ip:" + hasher.hash(ip); }
    private String ipBlockKey(String ip) { return "auth:login:block:ip:" + hasher.hash(ip); }
    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
