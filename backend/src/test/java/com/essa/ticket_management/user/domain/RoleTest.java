package com.essa.ticket_management.user.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoleTest {

    @Test
    void roleHasOnlyItsAssignedPermissions() {
        Role role = new Role("SUPPORT", null, Set.of(Permission.TICKET_ASSIGN, Permission.SLA_VIEW));

        assertTrue(role.hasPermission(Permission.TICKET_ASSIGN));
        assertTrue(role.hasPermission(Permission.SLA_VIEW));
        assertFalse(role.hasPermission(Permission.USER_MANAGE_ROLE));
    }

    @Test
    void roleWithNoPermissionsGrantsNothing() {
        Role role = new Role("EMPTY", null, Set.of());

        assertFalse(role.hasPermission(Permission.TICKET_VIEW_ANY));
    }
}
