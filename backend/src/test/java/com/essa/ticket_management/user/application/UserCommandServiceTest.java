package com.essa.ticket_management.user.application;

import com.essa.ticket_management.user.api.dto.ChangePasswordRequest;
import com.essa.ticket_management.user.application.exception.CurrentPasswordInvalidException;
import com.essa.ticket_management.user.application.exception.PasswordUnchangedException;
import com.essa.ticket_management.user.domain.User;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import com.essa.ticket_management.user.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;

import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserCommandServiceTest {
    @Mock UserMapper mapper;
    @Mock UserRepository users;
    @Mock PasswordEncoder passwordEncoder;
    @InjectMocks UserCommandService service;

    @Test
    void changesPasswordAfterVerifyingCurrentPassword() {
        User detachedUser = mock(User.class);
        User managedUser = mock(User.class);
        when(detachedUser.getId()).thenReturn(id(1));
        when(users.findById(id(1))).thenReturn(Optional.of(managedUser));
        when(managedUser.getPasswordHash()).thenReturn("old-hash");
        when(passwordEncoder.matches("Old1!pass", "old-hash")).thenReturn(true);
        when(passwordEncoder.matches("New1!pass", "old-hash")).thenReturn(false);
        when(passwordEncoder.encode("New1!pass")).thenReturn("new-hash");

        service.changePassword(detachedUser, new ChangePasswordRequest("Old1!pass", "New1!pass"));

        verify(managedUser).changePassword("new-hash");
        verify(detachedUser, never()).changePassword(anyString());
    }

    @Test
    void rejectsIncorrectCurrentPassword() {
        User user = managedUserWithPassword("old-hash");
        when(passwordEncoder.matches("Wrong1!pass", "old-hash")).thenReturn(false);

        assertThrows(CurrentPasswordInvalidException.class,
                () -> service.changePassword(user, new ChangePasswordRequest("Wrong1!pass", "New1!pass")));

        verify(user, never()).changePassword(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void rejectsSamePassword() {
        User user = managedUserWithPassword("old-hash");
        when(passwordEncoder.matches("Same1!pass", "old-hash")).thenReturn(true);

        assertThrows(PasswordUnchangedException.class,
                () -> service.changePassword(user, new ChangePasswordRequest("Same1!pass", "Same1!pass")));

        verify(user, never()).changePassword(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    private User managedUserWithPassword(String passwordHash) {
        User detachedUser = mock(User.class);
        User managedUser = mock(User.class);
        when(detachedUser.getId()).thenReturn(id(1));
        when(users.findById(id(1))).thenReturn(Optional.of(managedUser));
        when(managedUser.getPasswordHash()).thenReturn(passwordHash);
        return detachedUser;
    }
}
