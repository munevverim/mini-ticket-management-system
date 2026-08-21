package com.essa.ticket_management.auth.infrastructure.security;

import com.essa.ticket_management.auth.application.TokenService;
import com.essa.ticket_management.user.domain.User;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class JwtTokenService implements TokenService {
    private final JwtConfig config;
    private final Clock clock;
    private final byte[] secret;

    @Autowired
    public JwtTokenService(JwtConfig config) {
        this(config, Clock.systemUTC());
    }

    JwtTokenService(JwtConfig config, Clock clock) {
        this.config = config;
        this.clock = clock;
        this.secret = config.secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) throw new IllegalStateException("JWT secret must contain at least 32 bytes");
    }

    @Override
    public AccessToken issueAccessToken(User user) {
        Instant now = clock.instant();
        Instant expiry = now.plus(config.accessTokenExpiration());
        List<String> permissions = user.getRole().getPermissions().stream().map(Enum::name).toList();
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(config.issuer()).subject(user.getId().toString())
                .claim("email", user.getEmail()).claim("role", user.getRole().getName())
                .claim("permissions", permissions)
                .jwtID(UUID.randomUUID().toString()).issueTime(Date.from(now)).expirationTime(Date.from(expiry))
                .build();
        try {
            SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
            jwt.sign(new MACSigner(secret));
            return new AccessToken(jwt.serialize(), config.accessTokenExpiration().toSeconds());
        } catch (JOSEException exception) {
            throw new IllegalStateException("Access token could not be signed", exception);
        }
    }

    @Override
    public TokenClaims verify(String token) {
        try {
            SignedJWT jwt = SignedJWT.parse(token);
            if (!JWSAlgorithm.HS256.equals(jwt.getHeader().getAlgorithm()) || !jwt.verify(new MACVerifier(secret))) {
                throw new JOSEException("Invalid signature");
            }
            JWTClaimsSet c = jwt.getJWTClaimsSet();
            if (!config.issuer().equals(c.getIssuer()) || c.getExpirationTime() == null ||
                    !c.getExpirationTime().toInstant().isAfter(clock.instant())) throw new JOSEException("Expired token");
            List<String> permissions = c.getStringListClaim("permissions");
            return new TokenClaims(UUID.fromString(c.getSubject()), c.getStringClaim("email"),
                    c.getStringClaim("role"), permissions == null ? List.of() : permissions,
                    c.getJWTID(), c.getExpirationTime().toInstant());
        } catch (Exception exception) {
            throw new IllegalArgumentException("Invalid access token", exception);
        }
    }
}
