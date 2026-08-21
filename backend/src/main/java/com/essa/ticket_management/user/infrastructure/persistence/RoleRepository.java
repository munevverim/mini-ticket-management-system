package com.essa.ticket_management.user.infrastructure.persistence;

import com.essa.ticket_management.user.domain.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByIsDefaultTrue();

    boolean existsByNameIgnoreCase(String name);
}
