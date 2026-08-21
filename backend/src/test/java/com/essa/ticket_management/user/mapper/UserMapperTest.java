package com.essa.ticket_management.user.mapper;

import com.essa.ticket_management.TestRoles;
import com.essa.ticket_management.user.domain.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static com.essa.ticket_management.TestIds.id;

class UserMapperTest {
    private final UserMapper mapper = new UserMapper();

    @Test
    void mapsOnlyPublicUserFields() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(id(7));
        when(user.getName()).thenReturn("Essa");
        when(user.getSurname()).thenReturn("Verim");
        when(user.getEmail()).thenReturn("essa@example.com");
        when(user.getRole()).thenReturn(TestRoles.user());

        var response = mapper.toResponse(user);

        assertEquals(id(7), response.id());
        assertEquals("essa@example.com", response.email());
        assertEquals("USER", response.role().name());
        assertFalse(java.util.Arrays.stream(response.getClass().getRecordComponents())
                .anyMatch(component -> component.getName().toLowerCase().contains("password")));
    }
}
