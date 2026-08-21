package com.essa.ticket_management.user.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * An admin-defined bundle of permissions a user can be assigned. Permissions are a small,
 * rarely-changing set per role, so they're fetched eagerly — access-policy checks
 * (Role.hasPermission) and JWT issuance both need them as plain in-memory data, with no
 * repository dependency of their own.
 */
@Entity
@Table(name = "roles")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50, unique = true)
    private String name;

    @Column(length = 200)
    private String description;

    @Column(name = "is_default", nullable = false)
    private boolean isDefault;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "role_permissions", joinColumns = @JoinColumn(name = "role_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "permission")
    private Set<Permission> permissions = new LinkedHashSet<>();

    public Role(String name, String description, Set<Permission> permissions) {
        this.name = name;
        this.description = description;
        this.isDefault = false;
        this.permissions = new LinkedHashSet<>(permissions);
    }

    public void update(String name, String description, Set<Permission> permissions) {
        this.name = name;
        this.description = description;
        this.permissions = new LinkedHashSet<>(permissions);
    }

    public boolean hasPermission(Permission permission) {
        return permissions.contains(permission);
    }
}
