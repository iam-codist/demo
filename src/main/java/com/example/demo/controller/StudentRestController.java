package com.example.demo.controller;

import com.example.demo.model.Student;
import com.example.demo.service.StudentService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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


    // 1. Retrieve all students
    @GetMapping("/students")
    public List<Student> getStudents() {

        return studentService.getStudents();
    }


    // 2. Retrieve student using request parameter
    @GetMapping("/student")
    public ResponseEntity<Student> getStudentByParam(
        @RequestParam Integer id) {

        return ResponseEntity.ok(
            studentService.getStudentById(id)
        );
    }


    // 3. Retrieve student using path variable
    @GetMapping("/students/{id}")
    public ResponseEntity<Student> getStudentById(
        @PathVariable Integer id) {

        return ResponseEntity.ok(
            studentService.getStudentById(id)
        );
    }


    // 4. Filter students by department
    @GetMapping("/students/filter")
    public List<Student> filterStudents(
        @RequestParam String department) {

        return studentService.filterStudents(department);
    }


    // 5. Filter using multiple request parameters
    @GetMapping("/students/search")
    public List<Student> searchStudents(
        @RequestParam String department,
        @RequestParam Integer minId,
        @RequestParam Integer maxId) {

        return studentService.searchStudents(
            department,
            minId,
            maxId
        );
    }


    // 6. Retrieve using multiple path variables
    @GetMapping("/departments/{department}/students/{id}")
    public ResponseEntity<Student> getDepartmentStudent(
        @PathVariable String department,
        @PathVariable Integer id) {

        return ResponseEntity.ok(
            studentService.getDepartmentStudent(
                department,
                id
            )
        );
    }


    // 7. Combine path variable and optional request parameter
    @GetMapping("/departments/{department}/students")
    public List<Student> getStudentsByDepartment(
        @PathVariable String department,
        @RequestParam(required = false) String name) {

        return studentService.getStudentsByDepartment(
            department,
            name
        );
    }


    // 8. Create a single student
    @PostMapping("/students")
    public ResponseEntity<Student> addStudent(
        @RequestBody Student student) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(studentService.addStudent(student));
    }


    // 9. Create multiple students
    @PostMapping("/students/bulk")
    public ResponseEntity<List<Student>> addStudents(
        @RequestBody List<Student> students) {

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(studentService.addStudents(students));
    }


    // 10. Update complete student details - PUT
    @PutMapping("/students/{id}")
    public ResponseEntity<Student> updateStudent(
        @PathVariable Integer id,
        @RequestBody Student student) {

        return ResponseEntity.ok(
            studentService.updateStudent(id, student)
        );
    }


    // 11. Update partial student details - PATCH
    @PatchMapping("/students/{id}")
    public ResponseEntity<Student> patchStudent(
        @PathVariable Integer id,
        @RequestBody Student student) {

        return ResponseEntity.ok(
            studentService.patchStudent(id, student)
        );
    }


    // 12. Delete a single student
    @DeleteMapping("/students/{id}")
    public ResponseEntity<Void> deleteStudent(
        @PathVariable Integer id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }


    // 13. Delete multiple students
    @DeleteMapping("/students/bulk")
    public ResponseEntity<Void> deleteStudents(
        @RequestParam List<Integer> ids) {

        studentService.deleteStudents(ids);

        return ResponseEntity.noContent().build();
    }
}
