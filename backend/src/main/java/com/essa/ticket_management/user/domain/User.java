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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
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
