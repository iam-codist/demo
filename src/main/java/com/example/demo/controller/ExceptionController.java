package com.example.demo.controller;

import com.example.demo.exception.InvalidOperationException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exception")
public class ExceptionController {

    @GetMapping("/divide")
    public ResponseEntity<String> divide(
        @RequestParam int a,
        @RequestParam int b) {

        if (b == 0) {
            throw new InvalidOperationException(
                "Cannot divide by zero"
            );
        }

        int result = a / b;

        return ResponseEntity.ok(String.valueOf(result));
    }
}
