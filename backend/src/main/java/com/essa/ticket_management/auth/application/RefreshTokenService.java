package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.RefreshSession;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.auth.infrastructure.persistence.RefreshSessionRepository;
import com.essa.ticket_management.auth.infrastructure.security.JwtConfig;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {
    private static final Logger log = LoggerFactory.getLogger(RefreshTokenService.class);
    private final RefreshSessionRepository repository;
    private final JwtConfig config;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public IssuedRefreshToken issue(User user, boolean persistent) {
        return create(user, UUID.randomUUID(), persistent);
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public RotatedRefreshToken rotate(String rawToken) {
        RefreshSession current = find(rawToken);
        Instant now = Instant.now();
        if (current.isRevoked()) {
            if (current.getReplacedBy() == null) {
                log.debug("Revoked refresh token rejected. userId={}, familyId={}", userId(current), current.getFamilyId());
                throw new RefreshTokenRevokedException();
            }
            repository.revokeFamily(current.getFamilyId(), now);
            log.warn("Refresh token reuse detected; token family revoked. userId={}, familyId={}", userId(current), current.getFamilyId());
            throw new RefreshTokenReuseException();
        }
        if (current.isExpired(now)) {
            log.debug("Expired refresh token rejected. userId={}, familyId={}", userId(current), current.getFamilyId());
            throw new RefreshTokenExpiredException();
        }

        IssuedRefreshToken next = create(current.getUser(), current.getFamilyId(), current.isPersistent());
        current.revoke(now, hash(next.value()));
        log.debug("Refresh token rotated. userId={}, familyId={}", current.getUser().getId(), current.getFamilyId());
        return new RotatedRefreshToken(current.getUser(), next.value(), current.isPersistent());
    }

    @Transactional
    public void revoke(String rawToken, UUID expectedUserId) {
        RefreshSession session = find(rawToken);
        if (!session.getUser().getId().equals(expectedUserId)) {
            log.warn("Refresh token ownership mismatch. expectedUserId={}, actualUserId={}", expectedUserId, session.getUser().getId());
            throw new RefreshTokenInvalidException();
        }
        if (!session.isRevoked()) session.revoke(Instant.now(), null);
        log.debug("Refresh token revoked. userId={}, familyId={}", expectedUserId, session.getFamilyId());
    }

    private IssuedRefreshToken create(User user, UUID familyId, boolean persistent) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshSession(user, hash(value), familyId,
                Instant.now().plus(config.refreshTokenExpiration()), persistent));
        log.debug("Refresh token issued. userId={}, familyId={}", user.getId(), familyId);
        return new IssuedRefreshToken(value);
    }

    private RefreshSession find(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) throw new RefreshTokenInvalidException();
        return repository.findByTokenHashWithUser(hash(rawToken))
                .orElseThrow(RefreshTokenInvalidException::new);
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
            return java.util.HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private UUID userId(RefreshSession session) {
        return session.getUser() == null ? null : session.getUser().getId();
    }

    public record IssuedRefreshToken(String value) {}
    public record RotatedRefreshToken(User user, String value, boolean persistent) {}
}
