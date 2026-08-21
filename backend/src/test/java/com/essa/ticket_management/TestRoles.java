package com.essa.ticket_management;

import com.essa.ticket_management.user.domain.Permission;
import com.essa.ticket_management.user.domain.Role;

import java.util.EnumSet;
import java.util.Set;

/** Builds real Role entities carrying the same permission sets the V25 migration seeds, so
 *  tests can drive access-policy branches without a database. */
public final class TestRoles {
    private TestRoles() {}

    public static Role user() {
        return new Role("USER", null, Set.of());
    }

    public static Role manager() {
        return new Role("MANAGER", null, Set.of(
                Permission.TICKET_ASSIGN, Permission.TICKET_VIEW_ANY, Permission.TICKET_STATUS_CHANGE_ANY,
                Permission.TICKET_REOPEN_ANY, Permission.SUBTASK_ASSIGN, Permission.SUBTASK_MANAGE_ANY,
                Permission.USER_VIEW, Permission.REPORT_VIEW, Permission.SLA_VIEW));
    }

    public static Role admin() {
        return new Role("ADMIN", null, EnumSet.allOf(Permission.class));
    }
}
