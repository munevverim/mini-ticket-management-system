package com.essa.ticket_management.user.mapper;

import com.essa.ticket_management.user.api.dto.CurrentUserResponse;
import com.essa.ticket_management.user.api.dto.RoleSummaryResponse;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail(),
                toRoleSummary(user.getRole()), user.getCreatedAt(), user.getUpdatedAt());
    }

    public CurrentUserResponse toCurrentUserResponse(User user) {
        return new CurrentUserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail(),
                toRoleSummary(user.getRole()), user.getCreatedAt(), user.getUpdatedAt(), user.getRole().getPermissions());
    }

    private RoleSummaryResponse toRoleSummary(Role role) {
        return new RoleSummaryResponse(role.getId(), role.getName());
    }
}
