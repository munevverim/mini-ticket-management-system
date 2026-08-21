package com.essa.ticket_management.user.api;

import com.essa.ticket_management.shared.api.PageResponse;
import com.essa.ticket_management.user.api.dto.CurrentUserResponse;
import com.essa.ticket_management.user.api.dto.UserResponse;
import com.essa.ticket_management.user.application.UserQueryService;
import com.essa.ticket_management.user.application.UserCommandService;
import com.essa.ticket_management.user.api.dto.UpdateProfileRequest;
import com.essa.ticket_management.user.api.dto.ChangePasswordRequest;
import com.essa.ticket_management.user.api.dto.UpdateUserRoleRequest;
import jakarta.validation.Valid;
import com.essa.ticket_management.ticket.application.CurrentUserProvider;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
public class UserController {
    private final UserQueryService userQueryService;
    private final CurrentUserProvider currentUserProvider;
    private final UserCommandService userCommandService;

    @GetMapping("/me")
    public CurrentUserResponse getCurrentUser() {
        return userQueryService.getCurrentUser(currentUserProvider.get());
    }

    @PatchMapping("/me")
    public CurrentUserResponse updateCurrentUser(@Valid @RequestBody UpdateProfileRequest request) { return userCommandService.updateProfile(currentUserProvider.get(),request); }

    @PatchMapping("/me/password")
    public void changeCurrentUserPassword(@Valid @RequestBody ChangePasswordRequest request) {
        userCommandService.changePassword(currentUserProvider.get(), request);
    }

    @PatchMapping("/{id}/role")
    public UserResponse updateUserRole(@PathVariable UUID id, @Valid @RequestBody UpdateUserRoleRequest request) {
        return userCommandService.changeRole(id, request, currentUserProvider.get());
    }

    @GetMapping
    public PageResponse<UserResponse> getUsers(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return userQueryService.getUsers(pageable);
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(@PathVariable UUID id) {
        return userQueryService.getUserById(id);
    }
}
