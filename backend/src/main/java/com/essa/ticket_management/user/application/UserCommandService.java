package com.essa.ticket_management.user.application;

import com.essa.ticket_management.user.api.dto.UpdateProfileRequest;
import com.essa.ticket_management.user.api.dto.ChangePasswordRequest;
import com.essa.ticket_management.user.api.dto.UpdateUserRoleRequest;
import com.essa.ticket_management.user.api.dto.CurrentUserResponse;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.application.exception.RoleNotFoundException;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.application.exception.UserRoleChangeForbiddenException;
import com.essa.ticket_management.user.application.exception.CurrentPasswordInvalidException;
import com.essa.ticket_management.user.application.exception.PasswordUnchangedException;
import com.essa.ticket_management.user.domain.Permission;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.RoleRepository;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserCommandService {
    private static final Logger log = LoggerFactory.getLogger(UserCommandService.class);
    private final UserMapper mapper;
    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public CurrentUserResponse updateProfile(User user, UpdateProfileRequest request) {
        User managedUser = getManagedUser(user.getId());
        managedUser.updateProfile(request.name(), request.surname());
        return mapper.toCurrentUserResponse(managedUser);
    }

    @Transactional
    public void changePassword(User user, ChangePasswordRequest request) {
        User managedUser = getManagedUser(user.getId());
        if (!passwordEncoder.matches(request.currentPassword(), managedUser.getPasswordHash())) {
            throw new CurrentPasswordInvalidException();
        }
        if (passwordEncoder.matches(request.newPassword(), managedUser.getPasswordHash())) {
            throw new PasswordUnchangedException();
        }
        managedUser.changePassword(passwordEncoder.encode(request.newPassword()));
        log.info("User password changed. userId={}", managedUser.getId());
    }

    private User getManagedUser(UUID userId) {
        return users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
    }

    @Transactional
    public UserResponse changeRole(UUID userId, UpdateUserRoleRequest request, User actor) {
        if (!actor.getRole().hasPermission(Permission.USER_MANAGE_ROLE) || actor.getId().equals(userId)) {
            log.warn("User role change denied. actorId={}, targetUserId={}, actorRole={}", actor.getId(), userId, actor.getRole().getName());
            throw new UserRoleChangeForbiddenException();
        }
        User target = users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Role newRole = roles.findById(request.roleId()).orElseThrow(() -> new RoleNotFoundException(request.roleId()));
        String previousRoleName = target.getRole().getName();
        target.changeRole(newRole);
        log.info("User role changed. actorId={}, targetUserId={}, from={}, to={}", actor.getId(), target.getId(), previousRoleName, newRole.getName());
        return mapper.toResponse(target);
    }
}
