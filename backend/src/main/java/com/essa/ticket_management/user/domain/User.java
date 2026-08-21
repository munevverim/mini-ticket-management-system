package com.essa.ticket_management.user.domain;

import com.essa.ticket_management.shared.persistence.UuidBaseEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User extends UuidBaseEntity {
    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 100)
    private String surname;

    @Column(nullable = false, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Eager: a user's role (and its permissions) is needed essentially every time a User is
    // loaded — for access-policy checks, JWT issuance, /me — and CurrentUserProvider.get() is
    // routinely called as a bare method argument (evaluated before the callee's own
    // @Transactional boundary opens), so a lazy proxy here would be unreachable by the time
    // most callers touch it.
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    public User(String name, String surname, String email, String passwordHash, Role role) {
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public void updateProfile(String name, String surname) { this.name = name.trim(); this.surname = surname.trim(); }
    public void changePassword(String passwordHash) { this.passwordHash = passwordHash; }
    public void changeRole(Role role) { this.role = role; }
}
