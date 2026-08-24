package com.essa.ticket_management.user.domain;

/**
 * Fine-grained capabilities an actor may hold, independent of their {@link Role}. Access-policy
 * classes combine a permission check (role-derived, via {@link Role#hasPermission}) with per-resource
 * ownership checks (creator/assignee) — a permission never replaces an ownership check, it only
 * grants the "bypass ownership" branch that today's role checks used to grant directly.
 */
public enum Permission {
    TICKET_ASSIGN,
    TICKET_VIEW_ANY,
    TICKET_UPDATE_ANY,
    TICKET_DELETE_ANY,
    TICKET_STATUS_CHANGE_ANY,
    TICKET_REOPEN_ANY,
    SUBTASK_ASSIGN,
    SUBTASK_MANAGE_ANY,
    USER_VIEW,
    USER_MANAGE_ROLE,
    ROLE_MANAGE,
    REPORT_VIEW,
    SLA_VIEW,
    SLA_POLICY_MANAGE,
    SLA_CALENDAR_MANAGE,
    TICKET_CATEGORY_MANAGE,
    AUTOMATION_RULE_MANAGE
}
