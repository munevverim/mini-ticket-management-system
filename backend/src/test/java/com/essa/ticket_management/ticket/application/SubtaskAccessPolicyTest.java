package com.essa.ticket_management.ticket.application;

import com.essa.ticket_management.TestRoles;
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
        User assignee = user(TestRoles.user(), UUID.randomUUID());
        User manager = user(TestRoles.manager(), UUID.randomUUID());
        when(ticket.isAssignedTo(assignee)).thenReturn(true);

        assertDoesNotThrow(() -> policy.requireCreate(ticket, assignee));
        assertDoesNotThrow(() -> policy.requireCreate(ticket, manager));
    }

    @Test
    void unrelatedUserCannotCreateSubtask() {
        Ticket ticket = mock(Ticket.class);
        when(ticket.getId()).thenReturn(42L);
        User unrelated = user(TestRoles.user(), UUID.randomUUID());

        assertThrows(SubtaskOperationForbiddenException.class,
                () -> policy.requireCreate(ticket, unrelated));
    }

    @Test
    void onlyManagementMaySelectAnAssignee() {
        assertDoesNotThrow(() -> policy.requireAssign(42L, user(TestRoles.admin(), UUID.randomUUID())));
        assertThrows(SubtaskOperationForbiddenException.class,
                () -> policy.requireAssign(42L, user(TestRoles.user(), UUID.randomUUID())));
    }

    private User user(Role role, UUID id) {
        User user = mock(User.class);
        when(user.getRole()).thenReturn(role);
        when(user.getId()).thenReturn(id);
        return user;
    }
}
