package com.essa.ticket_management.auth.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class LogoutTransactionServiceTest {
    @Mock RefreshTokenService refreshTokenService;
    @InjectMocks LogoutTransactionService service;

    @Test
    void revokesRefreshTokenForAuthenticatedUser() {
        UUID userId = UUID.randomUUID();
        service.revokeRefreshToken("refresh", userId);
        verify(refreshTokenService).revoke("refresh", userId);
    }
}
