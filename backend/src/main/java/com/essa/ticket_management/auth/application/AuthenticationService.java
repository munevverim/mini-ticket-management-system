package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.api.dto.*;
import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.infrastructure.persistence.RoleRepository;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.api.dto.RoleSummaryResponse;
import com.essa.ticket_management.user.application.exception.DefaultRoleNotConfiguredException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private static final Logger log = LoggerFactory.getLogger(AuthenticationService.class);
    private static final String DUMMY_PASSWORD_HASH = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final TokenRevocationService tokenRevocationService;
    private final LogoutTransactionService logoutTransactionService;
    private final LoginProtectionService loginProtection;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) throw new EmailAlreadyExistsException();
        Role defaultRole = roleRepository.findByIsDefaultTrue().orElseThrow(DefaultRoleNotConfiguredException::new);
        try {
            User user = userRepository.save(new User(request.name().trim(), request.surname().trim(), email,
                    passwordEncoder.encode(request.password()), defaultRole));
            log.info("User registered. userId={}, role={}", user.getId(), user.getRole().getName());
            return new RegisterResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail(),
                    new RoleSummaryResponse(user.getRole().getId(), user.getRole().getName()));
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException();
        }
    }

    @Transactional
    public AuthResult login(LoginRequest request, String clientIp) {
        String email = normalizeEmail(request.email());
        loginProtection.requireAllowed(email, clientIp);
        User user = userRepository.findByEmailIgnoreCase(email).orElse(null);
        String passwordHash = user == null ? DUMMY_PASSWORD_HASH : user.getPasswordHash();
        boolean passwordMatches = passwordEncoder.matches(request.password(), passwordHash);
        if (user == null || !passwordMatches) {
            loginProtection.recordFailure(email, clientIp);
            log.warn("Login rejected. reason=invalid_credentials");
            throw new InvalidCredentialsException();
        }
        AuthResult result = tokens(user, refreshTokenService.issue(user, request.rememberMe()).value(), request.rememberMe());
        clearFailuresAfterCommit(email);
        log.info("User authenticated. userId={}, role={}", user.getId(), user.getRole().getName());
        return result;
    }

    @Transactional
    public AuthResult refresh(String refreshToken) {
        var rotated = refreshTokenService.rotate(refreshToken);
        log.debug("Access token refreshed. userId={}", rotated.user().getId());
        return tokens(rotated.user(), rotated.value(), rotated.persistent());
    }

    public void logout(String accessToken, String refreshToken) {
        TokenService.TokenClaims claims;
        try {
            claims = tokenService.verify(accessToken);
        } catch (IllegalArgumentException exception) {
            throw new AccessTokenInvalidException();
        }
        // Missing cookie (e.g. a repeated logout click) still revokes the access token below;
        // there is simply no refresh session left to revoke.
        if (refreshToken != null && !refreshToken.isBlank()) {
            // Returns only after the PostgreSQL transaction has committed.
            logoutTransactionService.revokeRefreshToken(refreshToken, claims.userId());
        }

        // Redis is deliberately updated after the database commit. Its failure
        // must never restore an already revoked refresh token.
        tokenRevocationService.revoke(claims);
        log.info("User logged out. userId={}", claims.userId());
    }

    private AuthResult tokens(User user, String refreshToken, boolean persistent) {
        TokenService.AccessToken access = tokenService.issueAccessToken(user);
        return new AuthResult(new AuthResponse(access.value(), "Bearer", access.expiresInSeconds()), refreshToken, persistent);
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }

    private void clearFailuresAfterCommit(String email) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            loginProtection.recordSuccess(email);
            return;
        }
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() { loginProtection.recordSuccess(email); }
        });
    }
}
