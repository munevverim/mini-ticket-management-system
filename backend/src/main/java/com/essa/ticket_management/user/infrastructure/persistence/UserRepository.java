package com.essa.ticket_management.user.infrastructure.persistence;

import com.essa.ticket_management.user.domain.Permission;
import com.essa.ticket_management.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.List;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByRoleId(Long roleId);

    @Query("select u from User u where :permission member of u.role.permissions")
    List<User> findAllByRolePermission(Permission permission);

    List<User> findAllByRole_Id(Long roleId);
}
