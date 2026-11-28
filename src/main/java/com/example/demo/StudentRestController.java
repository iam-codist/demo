package com.example.demo;

import com.example.demo.model.Student;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api")
public class StudentRestController {
    private final List<Student> students = new ArrayList<>(List.of(
        new Student(101, "Arun", "CSE", "CSE001"),
        new Student(102, "Priya", "IT", "CSE002"),
        new Student(103, "Kumar", "ECE", "CSE003"),
        new Student(104, "Divya", "CSE", "CSE004"),
        new Student(105, "Rahul", "EEE", "CSE005")
    ));

    @GetMapping("/students")
    public List<Student> getStudents() {
        return students;
    }

    @PostMapping("/students")
    public ResponseEntity<?> addStudent(@RequestBody Student student) {
        // Validate student details
        if (student == null ||
            student.getId() <= 0 ||
            student.getName() == null ||
            student.getName().isBlank() ||
            student.getDepartment() == null ||
            student.getDepartment().isBlank() ||
            student.getRollNumber() == null ||
            student.getRollNumber().isBlank()) {
            return ResponseEntity.badRequest()
                .body("Student details cannot be empty");
        }
        // Check for duplicates
        for (Student existingStudent : students) {
            if (existingStudent.getId() == student.getId()) {
                return ResponseEntity.status(409)
                    .body("Student ID already exists");
            }
            if (student.getRollNumber().equalsIgnoreCase(
                existingStudent.getRollNumber())) {
                return ResponseEntity.status(409)
                    .body("Roll Number already exists");
            }
        }
        // Insert student
        students.add(student);
        return ResponseEntity.status(201).body(student);
    }



    @PostMapping("/students/bulk")
    public ResponseEntity<?> addStudents(
        @RequestBody List<Student> newStudents) {

        if (newStudents.isEmpty()) {
            return ResponseEntity.badRequest()
                .body("Student list cannot be empty");
        }
        Set<Integer> ids = new HashSet<>();
        Set<String> rollNumbers = new HashSet<>();
        // Store existing IDs and roll numbers
        for (Student student : students) {
            ids.add(student.getId());
            if (student.getRollNumber() != null) {
                rollNumbers.add(
                    student.getRollNumber()
                        .toLowerCase(Locale.ROOT)
                );
            }
        }
        // Validate all incoming students
        for (Student student : newStudents) {
            if (student == null ||
                student.getId() <= 0 ||
                student.getName() == null ||
                student.getName().isBlank() ||
                student.getDepartment() == null ||
                student.getDepartment().isBlank() ||
                student.getRollNumber() == null ||
                student.getRollNumber().isBlank()) {
                return ResponseEntity.badRequest()
                    .body("Invalid student details");
            }
            if (!ids.add(student.getId())) {
                return ResponseEntity.status(409)
                    .body("Duplicate ID: " + student.getId());
            }
            if (!rollNumbers.add(
                student.getRollNumber()
                    .toLowerCase(Locale.ROOT))) {
                return ResponseEntity.status(409)
                    .body("Duplicate Roll Number: "
                        + student.getRollNumber());
            }
        }
        // Insert only after all records pass validation
        students.addAll(newStudents);
        return ResponseEntity.status(201)
            .body(newStudents);
    }

    @GetMapping("/student")
    public Student getStudent(@RequestParam("id") int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }
    @GetMapping("/students/{id}")
    public Student getStudentById(@PathVariable("id") int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return student;
            }
        }
        return null;
    }

    @GetMapping("/students/filter")
    public List<Student> filterStudents(
        @RequestParam("department") String department) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (student.getDepartment()
                .equalsIgnoreCase(department)) {
                result.add(student);
            }
        }
        return result;
    }
}
