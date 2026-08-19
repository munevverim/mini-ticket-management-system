package com.essa.ticket_management.user.domain;

public enum Role {
    USER,
    MANAGER,
    ADMIN;

    public boolean hasManagementPrivileges() {
        return this == MANAGER || this == ADMIN;
    }
}
