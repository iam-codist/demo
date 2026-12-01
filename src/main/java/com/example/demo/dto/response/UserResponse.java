package com.example.demo.dto.response;

import java.time.Instant;
import java.util.List;

public record UserResponse(Long id, String username, String email, String role, boolean enabled,
                           List<String> roles, Instant createdAt, Instant updatedAt) {}
