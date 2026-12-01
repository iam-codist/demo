package com.example.demo.service;

import com.example.demo.dto.request.AccessDefinition;
import com.example.demo.dto.response.*;
import com.example.demo.exception.*;
import com.example.demo.mapper.AccountMapper;
import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class AccessService {
    private final RoleRepository roles;
    private final PermissionRepository permissions;

    public AccessService(RoleRepository roles, PermissionRepository permissions) {
        this.roles = roles;
        this.permissions = permissions;
    }

    public List<RoleResponse> roles() {
        return roles.findAll().stream().map(AccountMapper::toResponse).toList();
    }
    public List<PermissionResponse> permissions() {
        return permissions.findAll().stream().map(AccountMapper::toResponse).toList();
    }

    @Transactional
    public RoleResponse createRole(AccessDefinition request) {
        validate(request);
        if (roles.findByName(request.name()).isPresent()) throw new ConflictException("Role already exists");
        return AccountMapper.toResponse(roles.saveAndFlush(new Role(request.name(), request.description())));
    }

    @Transactional
    public RoleResponse setPermissions(String roleName, Set<String> names) {
        if (names == null) throw new InvalidOperationException("permissions is required");
        // Public registrations always receive STUDENT. Keep its access ceiling fixed.
        if (Set.of("ADMIN", "STUDENT").contains(roleName))
            throw new ConflictException("The default ADMIN and STUDENT permissions are fixed");
        var role = roles.lockByName(roleName).orElseThrow(() -> new ResourceNotFoundException("Role not found"));
        Set<Permission> selection = new HashSet<>();
        for (String name : names) {
            selection.add(permissions.findByName(name).orElseThrow(() -> new InvalidOperationException("Unknown permission")));
        }
        role.replacePermissions(selection);
        return AccountMapper.toResponse(roles.saveAndFlush(role));
    }

    @Transactional
    public PermissionResponse createPermission(AccessDefinition request) {
        validate(request);
        if (permissions.findByName(request.name()).isPresent()) throw new ConflictException("Permission already exists");
        return AccountMapper.toResponse(permissions.saveAndFlush(new Permission(request.name(), request.description())));
    }

    private static void validate(AccessDefinition request) {
        if (request.name() == null || !request.name().matches("[A-Z][A-Z0-9_]{0,63}"))
            throw new InvalidOperationException("Use an uppercase name of up to 64 letters, digits or underscores");
        if (request.description() == null || request.description().isBlank() || request.description().length() > 255)
            throw new InvalidOperationException("Description must contain 1 to 255 characters");
    }
}
