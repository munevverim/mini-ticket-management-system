package com.essa.ticket_management.user.application;

import com.essa.ticket_management.user.api.dto.RoleResponse;
import com.essa.ticket_management.user.api.dto.SaveRoleRequest;
import com.essa.ticket_management.user.application.exception.RoleInUseException;
import com.essa.ticket_management.user.application.exception.RoleNameConflictException;
import com.essa.ticket_management.user.application.exception.RoleNotFoundException;
import com.essa.ticket_management.user.domain.Role;
import com.essa.ticket_management.user.infrastructure.persistence.RoleRepository;
import com.essa.ticket_management.user.infrastructure.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class RoleService {
    private final RoleRepository roles;
    private final UserRepository users;

    @Transactional(readOnly = true)
    public List<RoleResponse> list() {
        return roles.findAll().stream().map(this::toResponse).toList();
    }

    public RoleResponse create(SaveRoleRequest request) {
        String name = request.name().trim();
        if (roles.existsByNameIgnoreCase(name)) throw new RoleNameConflictException(name);
        Role saved = roles.save(new Role(name, blankToNull(request.description()), request.permissions()));
        return toResponse(saved);
    }

    public RoleResponse update(Long id, SaveRoleRequest request) {
        Role role = roles.findById(id).orElseThrow(() -> new RoleNotFoundException(id));
        String name = request.name().trim();
        if (!role.getName().equalsIgnoreCase(name) && roles.existsByNameIgnoreCase(name)) {
            throw new RoleNameConflictException(name);
        }
        role.update(name, blankToNull(request.description()), request.permissions());
        return toResponse(role);
    }

    public void delete(Long id) {
        Role role = roles.findById(id).orElseThrow(() -> new RoleNotFoundException(id));
        if (role.isDefault() || users.existsByRoleId(id)) {
            throw new RoleInUseException();
        }
        roles.delete(role);
    }

    private RoleResponse toResponse(Role role) {
        return new RoleResponse(role.getId(), role.getName(), role.getDescription(), role.isDefault(), role.getPermissions());
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
