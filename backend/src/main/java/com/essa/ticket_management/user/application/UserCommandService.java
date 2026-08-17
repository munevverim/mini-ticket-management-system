package com.essa.ticket_management.user.application;

import com.essa.ticket_management.user.api.dto.UpdateProfileRequest;
import com.essa.ticket_management.user.api.dto.UpdateUserRoleRequest;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.application.exception.UserRoleChangeForbiddenException;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserCommandService {
    private static final Logger log = LoggerFactory.getLogger(UserCommandService.class);
    private final UserMapper mapper;
    private final UserRepository users;

    @Transactional
    public UserResponse updateProfile(User user, UpdateProfileRequest request) {
        user.updateProfile(request.name(), request.surname());
        return mapper.toResponse(user);
    }

    @Transactional
    public UserResponse changeRole(UUID userId, UpdateUserRoleRequest request, User actor) {
        if (actor.getRole() != Role.ADMIN || actor.getId().equals(userId)) {
            log.warn("User role change denied. actorId={}, targetUserId={}, actorRole={}", actor.getId(), userId, actor.getRole());
            throw new UserRoleChangeForbiddenException();
        }
        User target = users.findById(userId).orElseThrow(() -> new UserNotFoundException(userId));
        Role previousRole = target.getRole();
        target.changeRole(request.role());
        log.info("User role changed. actorId={}, targetUserId={}, from={}, to={}", actor.getId(), target.getId(), previousRole, target.getRole());
        return mapper.toResponse(target);
    }
}
