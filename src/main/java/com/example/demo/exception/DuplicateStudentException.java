package com.example.demo.exception;

public class DuplicateStudentException
    extends RuntimeException {

    public DuplicateStudentException(String message) {
        super(message);
    }

    public static class DuplicateUserException {
    }
}
