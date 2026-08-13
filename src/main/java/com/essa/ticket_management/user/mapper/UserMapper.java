package com.essa.ticket_management.user.mapper;

import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.domain.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getSurname(), user.getEmail(),
                user.getRole(), user.getCreatedAt(), user.getUpdatedAt());
    }
}
