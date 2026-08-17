package com.essa.ticket_management.auth.domain;

import com.essa.ticket_management.user.domain.User;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "password_reset_tokens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PasswordResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
    @Column(name = "token_hash", nullable = false, unique = true, length = 64)
    private String tokenHash;
    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;
    @Column(name = "used_at")
    private Instant usedAt;
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public PasswordResetToken(User user, String hash, Instant expiresAt) {
        this.user = user;
        tokenHash = hash;
        this.expiresAt = expiresAt;
        createdAt = Instant.now();
    }

    public boolean usable() { return usedAt == null && expiresAt.isAfter(Instant.now()); }
    public void use() { usedAt = Instant.now(); }
}
