package com.example.demo.controller;

import com.example.demo.dto.request.RegisterRequest;
import com.example.demo.dto.response.UserResponse;
import com.example.demo.service.UserService;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;


    // Constructor Dependency Injection
    public AuthController(UserService userService) {

        this.userService = userService;
    }


    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) { return token; }

    // Register a new application user
    @PostMapping(value = "/register", consumes = "application/json")
    public ResponseEntity<UserResponse> register(
        @RequestBody RegisterRequest request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(userService.registerUser(request));
    }
}
