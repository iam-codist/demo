package com.example.demo.controller;

import com.example.demo.dto.request.*;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;

    public UserController(UserService users) { this.users = users; }

    @GetMapping
    @PreAuthorize("hasAuthority('perm:USER_READ')")
    public List<UserResponse> list() { return users.list(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('perm:USER_READ')")
    public UserResponse get(@PathVariable Long id) { return users.get(id); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('perm:USER_CREATE')")
    public UserResponse create(@RequestBody RegisterRequest request) { return users.registerUser(request); }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAuthority('perm:USER_UPDATE')")
    public UserResponse update(@PathVariable Long id, @RequestBody EmailRequest request) {
        return users.updateEmail(id, request.email());
    }

    @PutMapping("/{id}/enabled")
    @PreAuthorize("hasAuthority('perm:USER_DISABLE')")
    public UserResponse setEnabled(@PathVariable Long id, @RequestBody AccountStatus request) {
        return users.setEnabled(id, request.enabled());
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:ROLE_ASSIGN')")
    public UserResponse assignRoles(@PathVariable Long id, @RequestBody RoleSelection request) {
        return users.assignRoles(id, request.roles());
    }
}
