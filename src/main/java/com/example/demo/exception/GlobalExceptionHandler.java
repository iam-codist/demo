package com.example.demo.exception;

import jakarta.persistence.EntityExistsException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ProfileNotLinkedException.class)
    public ProblemDetail profileNotLinked(ProfileNotLinkedException error) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, error.getMessage());
        problem.setTitle("Academic profile not linked");
        problem.setProperty("code", "PROFILE_NOT_LINKED");
        return problem;
    }

    @ExceptionHandler({StudentNotFoundException.class, ResourceNotFoundException.class})
    public ResponseEntity<String> notFound(RuntimeException error) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error.getMessage());
    }
    @ExceptionHandler({DuplicateStudentException.class, DuplicateUserException.class, ConflictException.class})
    public ResponseEntity<String> conflict(RuntimeException error) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error.getMessage());
    }
    @ExceptionHandler({InvalidStudentException.class, InvalidUserException.class, InvalidOperationException.class})
    public ResponseEntity<String> invalid(RuntimeException error) {
        return ResponseEntity.badRequest().body(error.getMessage());
    }
    @ExceptionHandler({DataIntegrityViolationException.class, EntityExistsException.class})
    public ResponseEntity<String> constraintConflict() {
        return ResponseEntity.status(HttpStatus.CONFLICT).body("Data conflicts with a database constraint");
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> responseStatus(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode()).body(error.getReason());
    }
}
