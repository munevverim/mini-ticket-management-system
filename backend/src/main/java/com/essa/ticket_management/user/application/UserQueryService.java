package com.essa.ticket_management.user.application;

import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.user.api.dto.CurrentUserResponse;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.mapper.UserMapper;
import com.essa.ticket_management.user.domain.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserQueryService {
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getUsers(Pageable pageable) {
        return PageResponse.from(userRepository.findAll(pageable).map(userMapper::toResponse));
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(UUID id) {
        return userRepository.findById(id)
                .map(userMapper::toResponse)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public CurrentUserResponse getCurrentUser(User user) {
        return userMapper.toCurrentUserResponse(user);
    }
}
