package com.example.demo.dto.request;

public record RegisterRequest(String username, String email, String password) {
    @Override
    public String toString() { return "RegisterRequest[credentials redacted]"; }
}
