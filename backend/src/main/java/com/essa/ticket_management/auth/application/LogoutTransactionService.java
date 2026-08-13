package com.essa.ticket_management.auth.application;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LogoutTransactionService {
    private final RefreshTokenService refreshTokenService;

    @Transactional
    public void revokeRefreshToken(String refreshToken, Long userId) {
        refreshTokenService.revoke(refreshToken, userId);
    }
}
