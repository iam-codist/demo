package com.example.demo;

import com.example.demo.model.Student;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class StudentRestController {
    private final List<Student> students =
        new ArrayList<>(List.of(
            new Student(101, "Arun", "CSE", "CSE001"),
            new Student(102, "Priya", "IT", "IT001"),
            new Student(103, "Kumar", "ECE", "ECE001"),
            new Student(104, "Divya", "CSE", "CSE002"),
            new Student(105, "Rahul", "EEE", "EEE001")
        ));

    // ==========================================
    // 1. GET ALL STUDENTS
    // ==========================================
    @GetMapping("/students")
    public List<Student> getStudents() {
        return students;
    }

    // ==========================================
    // 2. GET STUDENT USING REQUEST PARAMETER
    // ==========================================
    @GetMapping("/student")
    public ResponseEntity<?> getStudent(
        @RequestParam("id") int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return ResponseEntity.ok(student);
            }
        }
        return ResponseEntity.status(404)
            .body("Student not found");
    }

    // ==========================================
    // 3. GET STUDENT USING PATH VARIABLE
    // ==========================================
    @GetMapping("/students/{id}")
    public ResponseEntity<?> getStudentById(
        @PathVariable("id") int id) {
        for (Student student : students) {
            if (student.getId() == id) {
                return ResponseEntity.ok(student);
            }
        }
        return ResponseEntity.status(404)
            .body("Student not found");
    }

    // ==========================================
    // 4. FILTER STUDENTS BY DEPARTMENT
    // ==========================================
    @GetMapping("/students/filter")
    public List<Student> filterStudents(
        @RequestParam("department") String department) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (department.equalsIgnoreCase(
                student.getDepartment())) {
                result.add(student);
            }
        }
        return result;
    }

    // ==========================================
    // 5. MULTIPLE REQUEST PARAMETERS
    // ==========================================
    @GetMapping("/students/search")
    public List<Student> searchStudents(
        @RequestParam("department") String department,
        @RequestParam("minId") int minId,
        @RequestParam("maxId") int maxId) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (department.equalsIgnoreCase(
                student.getDepartment())
                && student.getId() >= minId
                && student.getId() <= maxId) {

                result.add(student);
            }
        }
        return result;
    }

    // ==========================================
    // 6. MULTIPLE PATH VARIABLES
    // ==========================================
    @GetMapping("/departments/{department}/students/{id}")
    public ResponseEntity<?> getDepartmentStudent(
        @PathVariable("department") String department,
        @PathVariable("id") int id) {
        for (Student student : students) {
            if (department.equalsIgnoreCase(
                student.getDepartment())
                && student.getId() == id) {
                return ResponseEntity.ok(student);
            }
        }
        return ResponseEntity.status(404)
            .body("Student not found");
    }

    // ==========================================
    // 7. PATH VARIABLE + REQUEST PARAMETER
    // ==========================================
    @GetMapping("/departments/{department}/students")
    public List<Student> getStudentsByDepartment(
        @PathVariable("department") String department,
        @RequestParam(
            value = "name",
            required = false
        ) String name) {
        List<Student> result = new ArrayList<>();
        for (Student student : students) {
            if (department.equalsIgnoreCase(
                student.getDepartment())) {
                if (name == null ||
                    name.equalsIgnoreCase(student.getName())) {
                    result.add(student);
                }
            }
        }
        return result;
    }

    // ==========================================
    // 8. ADD INDIVIDUAL STUDENT
    // ==========================================
    @PostMapping("/students")
    public ResponseEntity<?> addStudent(
        @RequestBody Student student) {
        // Input validation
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
        // Duplicate validation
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
        students.add(student);
        return ResponseEntity.status(201).body(student);
    }


    // ==========================================
    // 9. ADD MULTIPLE STUDENTS
    // ==========================================
    @PostMapping("/students/bulk")
    public ResponseEntity<?> addStudents(
        @RequestBody List<Student> newStudents) {
        if (newStudents == null || newStudents.isEmpty()) {
            return ResponseEntity.badRequest()
                .body("Student list cannot be empty");
        }
        Set<Integer> ids = new HashSet<>();
        Set<String> rollNumbers = new HashSet<>();
        // Collect existing IDs and roll numbers
        for (Student student : students) {
            ids.add(student.getId());
            if (student.getRollNumber() != null) {

                rollNumbers.add(
                    student.getRollNumber()
                        .toLowerCase(Locale.ROOT)
                );
            }
        }
        // Validate incoming students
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
            // Duplicate ID
            if (!ids.add(student.getId())) {
                return ResponseEntity.status(409)
                    .body("Duplicate Student ID: "
                        + student.getId());
            }
            // Duplicate roll number
            if (!rollNumbers.add(
                student.getRollNumber()
                    .toLowerCase(Locale.ROOT))) {
                return ResponseEntity.status(409)
                    .body("Duplicate Roll Number: "
                        + student.getRollNumber());
            }
        }
        // Insert only after successful validation
        students.addAll(newStudents);
        return ResponseEntity.status(201)
            .body(newStudents);
    }

    // ==========================================
    // 10. UPDATE STUDENT - PUT
    // ==========================================
    @PutMapping("/students/{id}")
    public ResponseEntity<?> updateStudent(
        @PathVariable("id") int id,
        @RequestBody Student updatedStudent) {
        // Validate all editable properties
        if (updatedStudent == null ||
            updatedStudent.getName() == null ||
            updatedStudent.getName().isBlank() ||
            updatedStudent.getDepartment() == null ||
            updatedStudent.getDepartment().isBlank() ||
            updatedStudent.getRollNumber() == null ||
            updatedStudent.getRollNumber().isBlank()) {
            return ResponseEntity.badRequest()
                .body("Student details cannot be empty");
        }
        // Find the existing student
        Student existingStudent = null;
        for (Student student : students) {
            if (student.getId() == id) {
                existingStudent = student;
                break;
            }
        }
        if (existingStudent == null) {
            return ResponseEntity.status(404)
                .body("Student not found");
        }
        // Validate duplicate roll number
        for (Student student : students) {
            if (student.getId() != id &&
                updatedStudent.getRollNumber()
                    .equalsIgnoreCase(student.getRollNumber())) {
                return ResponseEntity.status(409)
                    .body("Roll Number already exists");
            }
        }
        // Update all editable properties
        existingStudent.setName(
            updatedStudent.getName());
        existingStudent.setDepartment(
            updatedStudent.getDepartment());
        existingStudent.setRollNumber(
            updatedStudent.getRollNumber());

        return ResponseEntity.ok(existingStudent);
    }

    // ==========================================
    // 11. PARTIAL UPDATE - PATCH
    // ==========================================
    @PatchMapping("/students/{id}")
    public ResponseEntity<?> patchStudent(
        @PathVariable("id") int id,
        @RequestBody Student updatedStudent) {
        // Find the existing student
        Student existingStudent = null;
        for (Student student : students) {
            if (student.getId() == id) {
                existingStudent = student;
                break;
            }
        }
        if (existingStudent == null) {
            return ResponseEntity.status(404)
                .body("Student not found");
        }
        // Check whether any update is provided
        if (updatedStudent == null ||
            (updatedStudent.getName() == null &&
                updatedStudent.getDepartment() == null &&
                updatedStudent.getRollNumber() == null)) {
            return ResponseEntity.badRequest()
                .body("No fields provided for update");
        }
        // Validate name
        if (updatedStudent.getName() != null &&
            updatedStudent.getName().isBlank()) {

            return ResponseEntity.badRequest()
                .body("Name cannot be empty");
        }
        // Validate department
        if (updatedStudent.getDepartment() != null &&
            updatedStudent.getDepartment().isBlank()) {
            return ResponseEntity.badRequest()
                .body("Department cannot be empty");
        }
        // Validate roll number
        if (updatedStudent.getRollNumber() != null) {
            if (updatedStudent.getRollNumber().isBlank()) {

                return ResponseEntity.badRequest()
                    .body("Roll Number cannot be empty");
            }
            for (Student student : students) {
                if (student.getId() != id &&
                    updatedStudent.getRollNumber()
                        .equalsIgnoreCase(student.getRollNumber())) {
                    return ResponseEntity.status(409)
                        .body("Roll Number already exists");
                }
            }
        }

        // Update only provided properties
        if (updatedStudent.getName() != null) {
            existingStudent.setName(
                updatedStudent.getName());
        }
        if (updatedStudent.getDepartment() != null) {
            existingStudent.setDepartment(
                updatedStudent.getDepartment());
        }
        if (updatedStudent.getRollNumber() != null) {

            existingStudent.setRollNumber(
                updatedStudent.getRollNumber());
        }
        return ResponseEntity.ok(existingStudent);
    }

    // ==========================================
    // 12. DELETE INDIVIDUAL STUDENT
    // ==========================================
    @DeleteMapping("/students/{id}")
    public ResponseEntity<?> deleteStudent(
        @PathVariable("id") int id) {
        boolean removed = students.removeIf(
            student -> student.getId() == id
        );
        if (!removed) {
            return ResponseEntity.status(404)
                .body("Student not found");
        }
        return ResponseEntity.noContent().build();
    }

    // ==========================================
    // 13. DELETE MULTIPLE STUDENTS
    // ==========================================
    @DeleteMapping("/students/bulk")
    public ResponseEntity<?> deleteStudents(
        @RequestParam("ids") List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return ResponseEntity.badRequest()
                .body("Student IDs cannot be empty");
        }
        boolean removed = students.removeIf(
            student -> ids.contains(student.getId())
        );
        if (!removed) {
            return ResponseEntity.status(404)
                .body("No matching students found");
        }
        return ResponseEntity.noContent().build();
    }

}
