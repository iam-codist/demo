package com.example.demo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/exception")
public class ExceptionController {
    @GetMapping("/divide")
    public String divide(){
        try {
            int a = 100;
            int b = 0;
            return String.valueOf(a / b);
        } catch (ArithmeticException exception) {
            return "Cannot divide by zero";
        }
    }
}
