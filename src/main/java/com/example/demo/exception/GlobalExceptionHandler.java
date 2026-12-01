package com.example.demo.exception;

import jakarta.persistence.EntityExistsException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 404 - Student Not Found
    @ExceptionHandler(StudentNotFoundException.class)
    public ResponseEntity<String> handleStudentNotFound(
        StudentNotFoundException exception) {

        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(exception.getMessage());
    }

    // 409 - Duplicate Student
    @ExceptionHandler(DuplicateStudentException.class)
    public ResponseEntity<String> handleDuplicateStudent(
        DuplicateStudentException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(exception.getMessage());
    }

    // 400 - Invalid Student Details
    @ExceptionHandler(InvalidStudentException.class)
    public ResponseEntity<String> handleInvalidStudent(
        InvalidStudentException exception) {

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(exception.getMessage());
    }

    // Database Constraint Violations
    @ExceptionHandler({
        DataIntegrityViolationException.class,
        EntityExistsException.class
    })
    public ResponseEntity<String> handleDatabaseError(
        RuntimeException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                "Student data conflicts with database constraints"
            );
    }

    // Existing Spring HTTP Exceptions
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleResponseStatus(
        ResponseStatusException exception) {

        return ResponseEntity
            .status(exception.getStatusCode())
            .body(exception.getReason());
    }

    // 400 - Handles invalid operations, such as division by zero
    @ExceptionHandler(InvalidOperationException.class)
    public ResponseEntity<String> handleInvalidOperation(
        InvalidOperationException exception) {

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(exception.getMessage());
    }

    // 409 - Handles duplicate username or email
    @ExceptionHandler(DuplicateUserException.class)
    public ResponseEntity<String> handleDuplicateUser(
        DuplicateUserException exception) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(exception.getMessage());
    }

    // 400 - Handles invalid user registration details
    @ExceptionHandler(InvalidUserException.class)
    public ResponseEntity<String> handleInvalidUser(
        InvalidUserException exception) {

        return ResponseEntity
            .status(HttpStatus.BAD_REQUEST)
            .body(exception.getMessage());
    }
}
