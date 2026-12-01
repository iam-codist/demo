package com.example.demo.mapper;

import com.example.demo.dto.response.*;
import com.example.demo.model.*;
import java.util.List;

public final class AccountMapper {
    private AccountMapper() {}

    public static UserResponse toResponse(User user) {
        List<String> roles = user.getRoles().stream().map(Role::getName).sorted().toList();
        // Keep the original single-role field deterministic for older registration clients.
        String primary = List.of("ADMIN", "TEACHER", "STUDENT").stream()
            .filter(roles::contains).findFirst().orElseGet(() -> roles.isEmpty() ? null : roles.getFirst());
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), primary,
            user.isEnabled(), roles, user.getCreatedAt(), user.getUpdatedAt());
    }

    public static RoleResponse toResponse(Role role) {
        var permissions = role.getPermissions().stream().map(Permission::getName).sorted().toList();
        return new RoleResponse(role.getName(), role.getDescription(), permissions);
    }

    public static PermissionResponse toResponse(Permission permission) {
        return new PermissionResponse(permission.getName(), permission.getDescription());
    }
}
