package com.essa.ticket_management.user.infrastructure.persistence;

import com.essa.ticket_management.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import com.essa.ticket_management.user.domain.Role;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    List<User> findAllByRoleIn(Collection<Role> roles);
}
