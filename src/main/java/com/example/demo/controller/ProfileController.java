package com.example.demo.controller;

import com.example.demo.dto.request.EmailRequest;
import com.example.demo.dto.response.*;
import com.example.demo.security.AcademicAccess;
import com.example.demo.service.UserService;
import java.security.Principal;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/profile")
public class ProfileController {
    private final UserService users;
    private final AcademicAccess academicAccess;

    public ProfileController(UserService users, AcademicAccess academicAccess) {
        this.users = users;
        this.academicAccess = academicAccess;
    }

    @GetMapping("/account")
    @PreAuthorize("hasAuthority('perm:PROFILE_READ')")
    public AccountProfileResponse profile(Authentication caller) {
        return users.accountProfile(caller.getName(), academicAccess.allows(caller, "STUDENT_READ"));
    }

    @GetMapping({"", "/student"})
    @PreAuthorize("hasAuthority('perm:PROFILE_READ')")
    public StudentResponse academicRecord(Principal principal) { return users.ownStudent(principal.getName()); }

    @PatchMapping
    @PreAuthorize("hasAuthority('perm:PROFILE_UPDATE')")
    public UserResponse update(Principal principal, @RequestBody EmailRequest request) {
        return users.updateOwnEmail(principal.getName(), request.email());
    }
}
