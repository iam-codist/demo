package com.example.demo.mapper;

import com.example.demo.dto.response.StudentResponse;
import com.example.demo.model.Student;

public final class StudentMapper {
    private StudentMapper() {}
    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getDepartment(), student.getRollNumber());
    }
}
