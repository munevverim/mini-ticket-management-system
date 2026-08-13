package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.RefreshSession;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.auth.infrastructure.persistence.RefreshSessionRepository;
import com.essa.ticket_management.auth.infrastructure.security.JwtConfig;
import lombok.RequiredArgsConstructor;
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
    private final RefreshSessionRepository repository;
    private final JwtConfig config;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional
    public IssuedRefreshToken issue(User user) {
        return create(user, UUID.randomUUID());
    }

    @Transactional(noRollbackFor = RefreshTokenReuseException.class)
    public RotatedRefreshToken rotate(String rawToken) {
        RefreshSession current = find(rawToken);
        Instant now = Instant.now();
        if (current.isRevoked()) {
            if (current.getReplacedBy() == null) {
                throw new RefreshTokenRevokedException();
            }
            repository.revokeFamily(current.getFamilyId(), now);
            throw new RefreshTokenReuseException();
        }
        if (current.isExpired(now)) throw new RefreshTokenExpiredException();

        IssuedRefreshToken next = create(current.getUser(), current.getFamilyId());
        current.revoke(now, hash(next.value()));
        return new RotatedRefreshToken(current.getUser(), next.value());
    }

    @Transactional
    public void revoke(String rawToken, Long expectedUserId) {
        RefreshSession session = find(rawToken);
        if (!session.getUser().getId().equals(expectedUserId)) throw new RefreshTokenInvalidException();
        if (!session.isRevoked()) session.revoke(Instant.now(), null);
    }

    private IssuedRefreshToken create(User user, UUID familyId) {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        String value = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        repository.save(new RefreshSession(user, hash(value), familyId,
                Instant.now().plus(config.refreshTokenExpiration())));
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

    public record IssuedRefreshToken(String value) {}
    public record RotatedRefreshToken(User user, String value) {}
}
