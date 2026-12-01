package com.example.demo.controller;

import com.example.demo.dto.request.StudentRequest;
import com.example.demo.dto.response.StudentResponse;
import com.example.demo.service.StudentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
@PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_READ')")
public class StudentRestController {
    private final StudentService students;

    public StudentRestController(StudentService students) {
        this.students = students;
    }

    @GetMapping("/students")
    public List<StudentResponse> getStudents() {
        return students.getStudents();
    }

    @GetMapping("/student")
    public StudentResponse getStudentByParam(@RequestParam Integer id) {
        return students.getStudentById(id);
    }

    @GetMapping("/students/{id}")
    public StudentResponse getStudentById(@PathVariable Integer id) {
        return students.getStudentById(id);
    }

    @GetMapping("/students/filter")
    public List<StudentResponse> filterStudents(@RequestParam String department) {
        return students.filterStudents(department);
    }

    @GetMapping("/students/search")
    public List<StudentResponse> searchStudents(@RequestParam String department, @RequestParam Integer minId,
                                                @RequestParam Integer maxId) {
        return students.searchStudents(department, minId, maxId);
    }

    @GetMapping("/departments/{department}/students/{id}")
    public StudentResponse getDepartmentStudent(@PathVariable String department, @PathVariable Integer id) {
        return students.getDepartmentStudent(department, id);
    }

    @GetMapping("/departments/{department}/students")
    public List<StudentResponse> getStudentsByDepartment(@PathVariable String department,
                                                        @RequestParam(required = false) String name) {
        return students.getStudentsByDepartment(department, name);
    }

    @PostMapping("/students")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_CREATE')")
    public StudentResponse addStudent(@RequestBody StudentRequest request) {
        return students.addStudent(request);
    }

    @PostMapping("/students/bulk")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_BULK_CREATE')")
    public List<StudentResponse> addStudents(@RequestBody List<StudentRequest> requests) {
        return students.addStudents(requests);
    }

    @PutMapping("/students/{id}")
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_UPDATE')")
    public StudentResponse updateStudent(@PathVariable Integer id, @RequestBody StudentRequest request) {
        return students.updateStudent(id, request);
    }

    @PatchMapping("/students/{id}")
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_UPDATE')")
    public StudentResponse patchStudent(@PathVariable Integer id, @RequestBody StudentRequest request) {
        return students.patchStudent(id, request);
    }

    @DeleteMapping("/students/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_DELETE')")
    public void deleteStudent(@PathVariable Integer id) {
        students.deleteStudent(id);
    }

    @DeleteMapping("/students/bulk")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("@academicAccess.allows(authentication, 'STUDENT_BULK_DELETE')")
    public void deleteStudents(@RequestParam List<Integer> ids) {
        students.deleteStudents(ids);
    }
}
