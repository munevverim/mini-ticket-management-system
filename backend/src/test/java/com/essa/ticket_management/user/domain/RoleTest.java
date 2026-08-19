package com.essa.ticket_management.user.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RoleTest {

    @Test
    void managerAndAdminHaveManagementPrivileges() {
        assertTrue(Role.MANAGER.hasManagementPrivileges());
        assertTrue(Role.ADMIN.hasManagementPrivileges());
    }

    @Test
    void regularUserDoesNotHaveManagementPrivileges() {
        assertFalse(Role.USER.hasManagementPrivileges());
    }
}
