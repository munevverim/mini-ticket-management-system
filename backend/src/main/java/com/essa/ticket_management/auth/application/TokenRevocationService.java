package com.essa.ticket_management.auth.application;

public interface TokenRevocationService {
    void revoke(TokenService.TokenClaims claims);
    boolean isRevoked(String tokenId);
}
