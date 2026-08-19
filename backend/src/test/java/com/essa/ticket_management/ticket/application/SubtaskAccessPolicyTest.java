package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.ticket.application.exception.SubtaskOperationForbiddenException;
import com.essa.ticket_management.ticket.domain.Ticket;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.domain.User;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubtaskAccessPolicyTest {
    private final SubtaskAccessPolicy policy = new SubtaskAccessPolicy();

    @Test
    void managementAndTicketAssigneeMayCreateSubtask() {
        Ticket ticket = mock(Ticket.class);
        User assignee = user(Role.USER, UUID.randomUUID());
        User manager = user(Role.MANAGER, UUID.randomUUID());
        when(ticket.getAssignedTo()).thenReturn(assignee);

        assertDoesNotThrow(() -> policy.requireCreate(ticket, assignee));
        assertDoesNotThrow(() -> policy.requireCreate(ticket, manager));
    }

    @Test
    void unrelatedUserCannotCreateSubtask() {
        Ticket ticket = mock(Ticket.class);
        User assignee = user(Role.USER, UUID.randomUUID());
        when(ticket.getId()).thenReturn(42L);
        when(ticket.getAssignedTo()).thenReturn(assignee);
        User unrelated = user(Role.USER, UUID.randomUUID());

        assertThrows(SubtaskOperationForbiddenException.class,
                () -> policy.requireCreate(ticket, unrelated));
    }

    @Test
    void onlyManagementMaySelectAnAssignee() {
        assertDoesNotThrow(() -> policy.requireAssign(42L, user(Role.ADMIN, UUID.randomUUID())));
        assertThrows(SubtaskOperationForbiddenException.class,
                () -> policy.requireAssign(42L, user(Role.USER, UUID.randomUUID())));
    }

    private User user(Role role, UUID id) {
        User user = mock(User.class);
        when(user.getRole()).thenReturn(role);
        when(user.getId()).thenReturn(id);
        return user;
    }
}
