package com.essa.ticket_management.auth.infrastructure.persistence;

import com.essa.ticket_management.auth.domain.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenHash(String hash);
    void deleteByUserId(UUID userId);
}
