package com.example.demo.exception;

public class ProfileNotLinkedException extends RuntimeException {
    public ProfileNotLinkedException() {
        super("No eligible academic profile is linked to this account. Contact an administrator to verify your identity.");
    }
}
