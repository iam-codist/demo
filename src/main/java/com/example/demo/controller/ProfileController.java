package com.example.demo.controller;

import com.example.demo.dto.request.EmailRequest;
import com.example.demo.dto.response.*;
import com.example.demo.service.UserService;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final UserService users;

    public ProfileController(UserService users) { this.users = users; }

    @GetMapping("/account")
    @PreAuthorize("hasAuthority('perm:PROFILE_READ')")
    public UserResponse profile(Principal principal) { return users.ownProfile(principal.getName()); }

    @GetMapping({"", "/student"})
    @PreAuthorize("hasAuthority('perm:PROFILE_READ')")
    public StudentResponse academicRecord(Principal principal) { return users.ownStudent(principal.getName()); }

    @PatchMapping
    @PreAuthorize("hasAuthority('perm:PROFILE_UPDATE')")
    public UserResponse update(Principal principal, @RequestBody EmailRequest request) {
        return users.updateOwnEmail(principal.getName(), request.email());
    }
}
