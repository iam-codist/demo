package com.example.demo.controller;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.*;
import com.example.demo.service.AccessService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AccessController {
    private final AccessService access;

    public AccessController(AccessService access) { this.access = access; }

    @GetMapping("/roles")
    @PreAuthorize("hasAuthority('perm:ROLE_READ')")
    public List<RoleResponse> roles() { return access.roles(); }

    @PostMapping("/roles")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:ROLE_MANAGE')")
    public RoleResponse createRole(@RequestBody AccessDefinition request) { return access.createRole(request); }

    @PutMapping("/roles/{name}/permissions")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:ROLE_MANAGE')")
    public RoleResponse setPermissions(@PathVariable String name, @RequestBody PermissionSelection request) {
        return access.setPermissions(name, request.permissions());
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasAuthority('perm:PERMISSION_READ')")
    public List<PermissionResponse> permissions() { return access.permissions(); }

    @PostMapping("/permissions")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:PERMISSION_MANAGE')")
    public PermissionResponse createPermission(@RequestBody AccessDefinition request) {
        return access.createPermission(request);
    }
}
