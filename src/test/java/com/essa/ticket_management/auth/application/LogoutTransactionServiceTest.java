package com.essa.ticket_management.auth.application;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LogoutTransactionServiceTest {
    @Mock RefreshTokenService refreshTokenService;
    @InjectMocks LogoutTransactionService service;

    @Test
    void revokesRefreshTokenForAuthenticatedUser() {
        service.revokeRefreshToken("refresh", 42L);
        verify(refreshTokenService).revoke("refresh", 42L);
    }
}
