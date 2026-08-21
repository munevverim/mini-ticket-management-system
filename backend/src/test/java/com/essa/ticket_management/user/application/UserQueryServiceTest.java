package com.essa.ticket_management.user.application;

import com.essa.ticket_management.user.api.dto.RoleSummaryResponse;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.application.exception.UserNotFoundException;
import com.essa.ticket_management.user.domain.*;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;

@ExtendWith(MockitoExtension.class)
class UserQueryServiceTest {
    @Mock UserRepository repository;
    @Mock UserMapper mapper;
    @InjectMocks UserQueryService service;

    @Test
    void returnsUserById() {
        User user = mock(User.class);
        UserResponse response = new UserResponse(id(1), "Essa", "Verim", "essa@example.com",
                new RoleSummaryResponse(1L, "USER"), null, null);
        when(repository.findById(id(1))).thenReturn(Optional.of(user));
        when(mapper.toResponse(user)).thenReturn(response);

        assertSame(response, service.getUserById(id(1)));
    }

    @Test
    void throwsNotFoundForUnknownUser() {
        when(repository.findById(id(99))).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class, () -> service.getUserById(id(99)));
    }

    @Test
    void returnsMappedPage() {
        Pageable pageable = PageRequest.of(0, 20);
        User user = mock(User.class);
        UserResponse response = new UserResponse(id(1), "Essa", "Verim", "essa@example.com",
                new RoleSummaryResponse(1L, "USER"), null, null);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(user), pageable, 1));
        when(mapper.toResponse(user)).thenReturn(response);

        var result = service.getUsers(pageable);

        assertEquals(List.of(response), result.content());
        assertEquals(1, result.totalElements());
    }
}
