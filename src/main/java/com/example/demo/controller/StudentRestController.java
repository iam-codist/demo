package com.example.demo.controller;

import com.example.demo.model.Student;
import com.example.demo.service.StudentService;

import jakarta.persistence.EntityExistsException;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api")
public class StudentRestController {

    private final StudentService studentService;

    // Constructor Dependency Injection
    public StudentRestController(
        StudentService studentService) {

        this.studentService = studentService;
    }


    // ==========================================
    // 1. GET ALL STUDENTS
    // ==========================================

    @GetMapping("/students")
    public List<Student> getStudents() {

        return studentService.getStudents();
    }


    // ==========================================
    // 2. GET STUDENT - REQUEST PARAMETER
    // ==========================================

    @GetMapping("/student")
    public ResponseEntity<?> getStudent(
        @RequestParam("id") Integer id) {

        return ResponseEntity.ok(
            studentService.getStudentById(id));
    }


    // ==========================================
    // 3. GET STUDENT - PATH VARIABLE
    // ==========================================

    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudentById(
        @PathVariable("id") Integer id) {

        return ResponseEntity.ok(
            studentService.getStudentById(id));
    }


    // ==========================================
    // 4. FILTER STUDENTS BY DEPARTMENT
    // ==========================================

    @GetMapping("/students/filter")
    public List<Student> filterStudents(
        @RequestParam("department")
        String department) {

        return studentService
            .filterStudents(department);
    }


    // ==========================================
    // 5. MULTIPLE REQUEST PARAMETERS
    // ==========================================

    @GetMapping("/students/search")
    public List<Student> searchStudents(
        @RequestParam("department")
        String department,

        @RequestParam("minId") Integer minId,
        @RequestParam("maxId") Integer maxId) {

        return studentService.searchStudents(
            department, minId, maxId);
    }


    // ==========================================
    // 6. MULTIPLE PATH VARIABLES
    // ==========================================

    @GetMapping("/departments/{department}/students/{id}")
    public ResponseEntity<?> getDepartmentStudent(
        @PathVariable("department")
        String department,

        @PathVariable("id") Integer id) {

        return ResponseEntity.ok(
            studentService.getDepartmentStudent(
                department, id));
    }


    // ==========================================
    // 7. PATH VARIABLE + REQUEST PARAMETER
    // ==========================================

    @GetMapping("/departments/{department}/students")
    public List<Student> getStudentsByDepartment(
        @PathVariable("department")
        String department,

        @RequestParam(
            value = "name",
            required = false
        ) String name) {

        return studentService
            .getStudentsByDepartment(
                department, name);
    }


    // ==========================================
    // 8. ADD INDIVIDUAL STUDENT
    // ==========================================

    @PostMapping("/students")
    public ResponseEntity<?> addStudent(
        @RequestBody Student student) {

        return ResponseEntity.status(201)
            .body(studentService
                .addStudent(student));
    }


    // ==========================================
    // 9. ADD MULTIPLE STUDENTS
    // ==========================================

    @PostMapping("/students/bulk")
    public ResponseEntity<?> addStudents(
        @RequestBody List<Student> newStudents) {

        return ResponseEntity.status(201)
            .body(studentService
                .addStudents(newStudents));
    }


    // ==========================================
    // 10. UPDATE STUDENT - PUT
    // ==========================================

    @PutMapping("/students/{id}")
    public ResponseEntity<?> updateStudent(
        @PathVariable("id") Integer id,
        @RequestBody Student updatedStudent) {

        return ResponseEntity.ok(
            studentService.updateStudent(
                id, updatedStudent));
    }


    // ==========================================
    // 11. PARTIAL UPDATE - PATCH
    // ==========================================

    @PatchMapping("/students/{id}")
    public ResponseEntity<?> patchStudent(
        @PathVariable("id") Integer id,
        @RequestBody Student updatedStudent) {

        return ResponseEntity.ok(
            studentService.patchStudent(
                id, updatedStudent));
    }


    // ==========================================
    // 12. DELETE INDIVIDUAL STUDENT
    // ==========================================

    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(
        @PathVariable("id") Integer id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }


    // ==========================================
    // 13. DELETE MULTIPLE STUDENTS
    // ==========================================

    @DeleteMapping("/students/bulk")
    public ResponseEntity<?> deleteStudents(
        @RequestParam("ids") List<Integer> ids) {

        studentService.deleteStudents(ids);

        return ResponseEntity.noContent().build();
    }


    // ==========================================
    // HANDLE BUSINESS VALIDATION ERRORS
    // ==========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<String> handleValidationError(
        ResponseStatusException exception) {

        return ResponseEntity
            .status(exception.getStatusCode())
            .body(exception.getReason());
    }


    // ==========================================
    // HANDLE DATABASE CONSTRAINT ERRORS
    // ==========================================

    @ExceptionHandler({
        DataIntegrityViolationException.class,
        EntityExistsException.class
    })
    public ResponseEntity<String> handleDatabaseError(
        RuntimeException exception) {

        return ResponseEntity.status(409)
            .body("Student data conflicts with database constraints");
    }
}
