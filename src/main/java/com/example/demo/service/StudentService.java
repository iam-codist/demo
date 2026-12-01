package com.example.demo.service;

import com.example.demo.dto.request.StudentRequest;
import com.example.demo.dto.response.StudentResponse;
import com.example.demo.exception.*;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class StudentService {
    private final StudentRepository students;
    private final EntityManager entities;

    public StudentService(StudentRepository students, EntityManager entities) {
        this.students = students;
        this.entities = entities;
    }

    public List<StudentResponse> getStudents() { return responses(students.findAll()); }
    public StudentResponse getStudentById(Integer id) {
        return StudentMapper.toResponse(students.findById(id).orElseThrow(() -> missing(id)));
    }
    public List<StudentResponse> filterStudents(String department) {
        return responses(students.findByDepartmentIgnoreCase(department));
    }
    public List<StudentResponse> searchStudents(String department, Integer minId, Integer maxId) {
        return responses(students.findByDepartmentIgnoreCaseAndIdBetween(department, minId, maxId));
    }
    public StudentResponse getDepartmentStudent(String department, Integer id) {
        return StudentMapper.toResponse(students.findByDepartmentIgnoreCaseAndId(department, id)
            .orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id + " in department: " + department)));
    }
    public List<StudentResponse> getStudentsByDepartment(String department, String name) {
        if (name == null) return filterStudents(department);
        return responses(students.findByDepartmentIgnoreCaseAndNameIgnoreCase(department, name));
    }

    @Transactional
    public StudentResponse addStudent(StudentRequest request) {
        return addStudents(Collections.singletonList(request)).getFirst();
    }

    @Transactional
    public List<StudentResponse> addStudents(List<StudentRequest> requests) {
        if (requests == null || requests.isEmpty()) throw new InvalidStudentException("Student list cannot be empty");
        Set<Integer> ids = new HashSet<>();
        Set<String> rolls = new HashSet<>();
        List<Student> created = new ArrayList<>();
        for (StudentRequest request : requests) {
            if (request == null || request.id() == null || request.id() <= 0)
                throw new InvalidStudentException("Invalid student details");
            validateFields(request.name(), request.department(), request.rollNumber());
            if (!ids.add(request.id()) || students.existsById(request.id()))
                throw new DuplicateStudentException("Student ID already exists: " + request.id());
            if (!rolls.add(request.rollNumber().toLowerCase(Locale.ROOT)) || students.existsByRollNumberIgnoreCase(request.rollNumber()))
                throw new DuplicateStudentException("Roll Number already exists: " + request.rollNumber());
            created.add(new Student(request.id(), request.name(), request.department(), request.rollNumber()));
        }
        // IDs are assigned in class. persist makes a concurrent duplicate an insert conflict.
        created.forEach(entities::persist);
        students.flush();
        return responses(created);
    }

    @Transactional
    public StudentResponse updateStudent(Integer id, StudentRequest request) {
        Student existing = locked(id);
        return applyFields(existing, request.name(), request.department(), request.rollNumber());
    }

    @Transactional
    public StudentResponse patchStudent(Integer id, StudentRequest request) {
        Student existing = locked(id);
        if (request.name() == null && request.department() == null && request.rollNumber() == null)
            throw new InvalidStudentException("No fields provided for update");
        return applyFields(existing, Objects.requireNonNullElse(request.name(), existing.getName()),
            Objects.requireNonNullElse(request.department(), existing.getDepartment()),
            Objects.requireNonNullElse(request.rollNumber(), existing.getRollNumber()));
    }

    private StudentResponse applyFields(Student student, String name, String department, String roll) {
        validateFields(name, department, roll);
        if (students.existsByRollNumberIgnoreCaseAndIdNot(roll, student.getId()))
            throw new DuplicateStudentException("Roll Number already exists: " + roll);
        student.setName(name);
        student.setDepartment(department);
        student.setRollNumber(roll);
        return StudentMapper.toResponse(students.saveAndFlush(student));
    }

    @Transactional
    public void deleteStudent(Integer id) { students.delete(locked(id)); }

    @Transactional
    public void deleteStudents(List<Integer> ids) {
        if (ids == null || ids.isEmpty() || ids.contains(null))
            throw new InvalidStudentException("Student IDs cannot be empty");
        var found = students.findAllById(ids);
        if (found.isEmpty()) throw new StudentNotFoundException("No matching students found");
        students.deleteAll(found);
    }

    private Student locked(Integer id) { return students.lockById(id).orElseThrow(() -> missing(id)); }
    private StudentNotFoundException missing(Integer id) {
        return new StudentNotFoundException("Student not found with ID: " + id);
    }
    private static List<StudentResponse> responses(List<Student> records) {
        return records.stream().map(StudentMapper::toResponse).toList();
    }
    private static void validateFields(String name, String department, String roll) {
        if (invalid(name) || invalid(department) || invalid(roll))
            throw new InvalidStudentException("Student fields must contain 1 to 255 characters");
    }
    private static boolean invalid(String field) { return field == null || field.isBlank() || field.length() > 255; }
}
