package com.essa.ticket_management.auth.application;

import com.essa.ticket_management.auth.application.exception.PasswordResetTokenInvalidException;
import com.essa.ticket_management.auth.domain.PasswordResetToken;
import com.essa.ticket_management.auth.infrastructure.email.ResendEmailClient;
import com.essa.ticket_management.auth.infrastructure.persistence.PasswordResetTokenRepository;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
@RequiredArgsConstructor
public class PasswordResetService {
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final PasswordEncoder encoder;
    private final ResendEmailClient email;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Transactional
    public void request(String address) {
        users.findByEmailIgnoreCase(address.trim()).ifPresent(user -> {
            tokens.deleteByUserId(user.getId());
            String raw = random();
            tokens.save(new PasswordResetToken(user, hash(raw), Instant.now().plus(Duration.ofMinutes(30))));
            email.sendPasswordReset(user.getEmail(), frontendUrl + "/reset-password?token=" + raw);
        });
    }

    @Transactional
    public void reset(String raw, String password) {
        var token = tokens.findByTokenHash(hash(raw))
                .orElseThrow(PasswordResetTokenInvalidException::new);
        if (!token.usable()) {
            throw new PasswordResetTokenInvalidException();
        }
        token.getUser().changePassword(encoder.encode(password));
        token.use();
    }

    private String random() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String value) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is not available", exception);
        }
    }
}
