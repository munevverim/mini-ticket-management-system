package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.user.domain.User;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TokenService {
    AccessToken issueAccessToken(User user);
    TokenClaims verify(String token);

    record AccessToken(String value, long expiresInSeconds) {}
    record TokenClaims(UUID userId, String email, String role, List<String> permissions, String tokenId, Instant expiresAt) {}
}
