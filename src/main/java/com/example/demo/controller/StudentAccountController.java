package com.example.demo.controller;

import com.example.demo.dto.response.AccountCandidate;
import com.example.demo.dto.response.StudentResponse;
import com.example.demo.service.StudentAccountService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StudentAccountController {
    private final StudentAccountService mapping;

    public StudentAccountController(StudentAccountService mapping) {
        this.mapping = mapping;
    }

    @GetMapping("/admin/students/unlinked")
    public List<StudentResponse> unlinkedStudents() {
        return mapping.unlinkedStudents();
    }

    @GetMapping("/admin/users/unlinked")
    public List<AccountCandidate> unlinkedUsers() {
        return mapping.unlinkedUsers();
    }

    @PutMapping({"/admin/students/{studentId}/link-user/{userId}", "/users/{userId}/student/{studentId}"})
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void link(@PathVariable Integer studentId, @PathVariable Long userId) {
        mapping.link(studentId, userId);
    }

    @DeleteMapping("/admin/students/{studentId}/link-user")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlink(@PathVariable Integer studentId) {
        mapping.unlink(studentId);
    }

    @DeleteMapping("/users/{userId}/student")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlinkByUser(@PathVariable Long userId) {
        mapping.unlinkByUser(userId);
    }
}
