package com.example.demo.service;

import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserResponse;

import com.example.demo.model.User;
import com.example.demo.model.Role;

import com.example.demo.repository.UserRepository;

import com.example.demo.exception.DuplicateUserException;
import com.example.demo.exception.InvalidUserException;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;


    // Constructor Dependency Injection
    public UserService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    // Register a new user
    @Transactional
    public UserResponse registerUser(
        RegisterRequest request) {

        // 1. Validate registration details
        validateRegistration(request);


        // 2. Normalize username and email
        String username = request.username()
            .trim()
            .toLowerCase(Locale.ROOT);

        String email = request.email()
            .trim()
            .toLowerCase(Locale.ROOT);


        // 3. Check duplicate username
        if (userRepository.existsByUsername(username)) {

            throw new DuplicateUserException(
                "Username already exists"
            );
        }


        // 4. Check duplicate email
        if (userRepository.existsByEmail(email)) {

            throw new DuplicateUserException(
                "Email already exists"
            );
        }


        // 5. Hash password using BCrypt
        String encodedPassword =
            passwordEncoder.encode(
                request.password()
            );


        // 6. Create User entity
        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(encodedPassword);

        // Public registration always creates a STUDENT
        user.setRole(Role.STUDENT);

        user.setEnabled(true);


        // 7. Save user in PostgreSQL
        User savedUser =
            userRepository.saveAndFlush(user);


        // 8. Convert Entity into Response DTO
        return new UserResponse(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail(),
            savedUser.getRole(),
            savedUser.isEnabled()
        );
    }


    // Validate user registration details
    private void validateRegistration(
        RegisterRequest request) {

        if (request == null) {

            throw new InvalidUserException(
                "Registration details cannot be empty"
            );
        }


        // Validate username
        if (request.username() == null
            || request.username().isBlank()) {

            throw new InvalidUserException(
                "Username cannot be empty"
            );
        }

        if (request.username().trim().length() < 3
            || request.username().trim().length() > 50) {

            throw new InvalidUserException(
                "Username must contain 3 to 50 characters"
            );
        }


        // Validate email
        if (request.email() == null
            || request.email().isBlank()) {

            throw new InvalidUserException(
                "Email cannot be empty"
            );
        }

        if (request.email().trim().length() > 254
            || !request.email().trim().matches(
            "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new InvalidUserException(
                "Invalid email address"
            );
        }


        // Validate password
        if (request.password() == null
            || request.password().isBlank()) {

            throw new InvalidUserException(
                "Password cannot be empty"
            );
        }

        if (request.password().length() < 8) {

            throw new InvalidUserException(
                "Password must contain at least 8 characters"
            );
        }

        // BCrypt supports passwords up to 72 bytes
        if (request.password()
            .getBytes(StandardCharsets.UTF_8)
            .length > 72) {

            throw new InvalidUserException(
                "Password cannot exceed 72 UTF-8 bytes"
            );
        }
    }
}
