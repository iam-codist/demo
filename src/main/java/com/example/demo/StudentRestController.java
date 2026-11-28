package com.example.demo;

import com.example.demo.model.Student;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class StudentRestController {

    private final List<Student> students = List.of(
        new Student(101, "Arun", "CSE", "110128"),
        new Student(102, "Priya", "IT", "110127"),
        new Student(103, "Kumar", "ECE", "110128"),
        new Student(104, "Divya", "CSE", "110129"),
        new Student(105, "Rahul", "EEE", "110130")

    );

    @GetMapping("/students")
    public List<Student> getStudents() {
        return students;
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
}
