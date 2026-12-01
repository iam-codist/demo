package com.example.demo.controller;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserResponse;
import com.example.demo.service.UserService;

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


    // Register a new application user
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(
        @RequestBody RegisterRequest request) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(userService.registerUser(request));
    }
}
