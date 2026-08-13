package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.api.dto.*;
import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.domain.Role;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthenticationService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final RefreshTokenService refreshTokenService;
    private final TokenRevocationService tokenRevocationService;
    private final LogoutTransactionService logoutTransactionService;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        String email = normalizeEmail(request.email());
        if (userRepository.existsByEmailIgnoreCase(email)) throw new EmailAlreadyExistsException();
        try {
            User user = userRepository.save(new User(request.name().trim(), request.surname().trim(), email,
                    passwordEncoder.encode(request.password()), Role.USER));
            return new RegisterResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail(), user.getRole());
        } catch (DataIntegrityViolationException exception) {
            throw new EmailAlreadyExistsException();
        }
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmailIgnoreCase(normalizeEmail(request.email()))
                .orElseThrow(InvalidCredentialsException::new);
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) throw new InvalidCredentialsException();
        return tokens(user, refreshTokenService.issue(user).value());
    }

    @Transactional
    public AuthResponse refresh(String refreshToken) {
        var rotated = refreshTokenService.rotate(refreshToken);
        return tokens(rotated.user(), rotated.value());
    }

    public void logout(String accessToken, String refreshToken) {
        TokenService.TokenClaims claims;
        try {
            claims = tokenService.verify(accessToken);
        } catch (IllegalArgumentException exception) {
            throw new AccessTokenInvalidException();
        }
        // Returns only after the PostgreSQL transaction has committed.
        logoutTransactionService.revokeRefreshToken(refreshToken, claims.userId());

        // Redis is deliberately updated after the database commit. Its failure
        // must never restore an already revoked refresh token.
        tokenRevocationService.revoke(claims);
    }

    private AuthResponse tokens(User user, String refreshToken) {
        TokenService.AccessToken access = tokenService.issueAccessToken(user);
        return new AuthResponse(access.value(), refreshToken, "Bearer", access.expiresInSeconds());
    }

    private String normalizeEmail(String email) { return email.trim().toLowerCase(Locale.ROOT); }
}
