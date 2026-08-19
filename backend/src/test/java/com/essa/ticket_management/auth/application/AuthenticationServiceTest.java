package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.api.dto.*;
import com.essa.ticket_management.auth.application.exception.*;
import com.essa.ticket_management.auth.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.domain.Role;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {
    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @Mock TokenService tokenService;
    @Mock RefreshTokenService refreshTokens;
    @Mock TokenRevocationService tokenRevocations;
    @Mock LogoutTransactionService logoutTransactionService;
    @Mock LoginProtectionService loginProtection;
    @InjectMocks AuthenticationService service;

    @Test
    void registerNormalizesEmailAndHashesPassword() {
        when(passwordEncoder.encode("password123")).thenReturn("hash");
        when(users.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        RegisterResponse response = service.register(new RegisterRequest(" Essa ", " Verim ",
                " ESSA@EXAMPLE.COM ", "password123"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(users).save(captor.capture());
        assertEquals("essa@example.com", captor.getValue().getEmail());
        assertEquals("hash", captor.getValue().getPasswordHash());
        assertEquals(Role.USER, response.role());
    }

    @Test
    void loginDoesNotRevealWhetherEmailOrPasswordWasWrong() {
        when(users.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(new LoginRequest("missing@example.com", "password123"), "127.0.0.1"));
        verify(loginProtection).recordFailure("missing@example.com", "127.0.0.1");
    }

    @Test
    void loginIssuesBothTokensForValidCredentials() {
        User user = new User("Essa", "Verim", "essa@example.com", "hash", Role.USER);
        when(users.findByEmailIgnoreCase(user.getEmail())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hash")).thenReturn(true);
        when(refreshTokens.issue(user)).thenReturn(new RefreshTokenService.IssuedRefreshToken("refresh"));
        when(tokenService.issueAccessToken(user)).thenReturn(new TokenService.AccessToken("access", 900));

        AuthResponse response = service.login(new LoginRequest(user.getEmail(), "password123"), "127.0.0.1");

        assertEquals("access", response.accessToken());
        assertEquals("refresh", response.refreshToken());
        assertEquals(900, response.expiresIn());
        verify(loginProtection).recordSuccess(user.getEmail());
    }

    @Test
    void logoutRevokesRefreshAndAccessTokens() {
        UUID userId = UUID.randomUUID();
        TokenService.TokenClaims claims = new TokenService.TokenClaims(
                userId, "essa@example.com", "USER", "jti-1", Instant.now().plusSeconds(600));
        when(tokenService.verify("access")).thenReturn(claims);

        service.logout("access", "refresh");

        verify(logoutTransactionService).revokeRefreshToken("refresh", userId);
        verify(tokenRevocations).revoke(claims);
    }

    @Test
    void logoutRejectsInvalidAccessTokenWithoutRevokingRefreshToken() {
        when(tokenService.verify("invalid")).thenThrow(new IllegalArgumentException());

        assertThrows(AccessTokenInvalidException.class, () -> service.logout("invalid", "refresh"));
        verifyNoInteractions(logoutTransactionService, tokenRevocations);
    }
}
