package com.example.demo;

import com.example.demo.model.Student;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class StudentRestController {
    private final List<Student> students = new ArrayList<>(List.of(
        new Student(101, "Arun", "CSE", "110128"),
        new Student(102, "Priya", "IT", "110127"),
        new Student(103, "Kumar", "ECE", "110128"),
        new Student(104, "Divya", "CSE", "110129"),
        new Student(105, "Rahul", "EEE", "110130")
    ));

    @GetMapping("/students")
    public List<Student> getStudents() {
        return students;
    }

    @PostMapping("/students")
    public Student addStudent(@RequestBody Student student) {
        students.add(student);
        return student;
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
