package com.example.demo.service;

import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;

import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.exception.DuplicateStudentException;
import com.example.demo.exception.InvalidStudentException;

import jakarta.persistence.EntityManager;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final EntityManager entityManager;

    // Constructor Dependency Injection
    public StudentService(
        StudentRepository studentRepository,
        EntityManager entityManager) {

        this.studentRepository = studentRepository;
        this.entityManager = entityManager;
    }


    // 1. Retrieve all students
    public List<Student> getStudents() {

        return studentRepository.findAll();
    }


    // 2. Retrieve student by ID
    public Student getStudentById(Integer id) {

        return studentRepository.findById(id)
            .orElseThrow(() ->
                new StudentNotFoundException(
                    "Student not found with ID: " + id
                )
            );
    }


    // 3. Filter students by department
    public List<Student> filterStudents(String department) {

        return studentRepository
            .findByDepartmentIgnoreCase(department);
    }


    // 4. Filter students by department and ID range
    public List<Student> searchStudents(
        String department,
        Integer minId,
        Integer maxId) {

        return studentRepository
            .findByDepartmentIgnoreCaseAndIdBetween(
                department,
                minId,
                maxId
            );
    }


    // 5. Retrieve student by department and ID
    public Student getDepartmentStudent(
        String department,
        Integer id) {

        return studentRepository
            .findByDepartmentIgnoreCaseAndId(department, id)
            .orElseThrow(() ->
                new StudentNotFoundException(
                    "Student not found with ID: " + id
                        + " in department: " + department
                )
            );
    }


    // 6. Retrieve students by department and optional name
    public List<Student> getStudentsByDepartment(
        String department,
        String name) {

        if (name == null) {

            return studentRepository
                .findByDepartmentIgnoreCase(department);
        }

        return studentRepository
            .findByDepartmentIgnoreCaseAndNameIgnoreCase(
                department,
                name
            );
    }


    // 7. Create a single student
    @Transactional
    public Student addStudent(Student student) {

        validateStudent(student, true);

        // Check duplicate student ID
        if (studentRepository.existsById(student.getId())) {

            throw new DuplicateStudentException(
                "Student ID already exists: "
                    + student.getId()
            );
        }

        // Check duplicate roll number
        if (studentRepository.existsByRollNumberIgnoreCase(
            student.getRollNumber())) {

            throw new DuplicateStudentException(
                "Roll Number already exists: "
                    + student.getRollNumber()
            );
        }

        // Persist new student
        entityManager.persist(student);

        // Execute pending database operations
        studentRepository.flush();

        return student;
    }


    // 8. Create multiple students
    @Transactional
    public List<Student> addStudents(
        List<Student> newStudents) {

        // Validate empty list
        if (newStudents == null || newStudents.isEmpty()) {

            throw new InvalidStudentException(
                "Student list cannot be empty"
            );
        }

        Set<Integer> studentIds = new HashSet<>();
        Set<String> rollNumbers = new HashSet<>();

        // Validate all students before insertion
        for (Student student : newStudents) {

            validateStudent(student, true);

            // Check duplicate ID within request
            if (!studentIds.add(student.getId())) {

                throw new DuplicateStudentException(
                    "Duplicate Student ID: "
                        + student.getId()
                );
            }

            // Normalize roll number for case-insensitive comparison
            String normalizedRollNumber =
                student.getRollNumber()
                    .toLowerCase(Locale.ROOT);

            // Check duplicate roll number within request
            if (!rollNumbers.add(normalizedRollNumber)) {

                throw new DuplicateStudentException(
                    "Duplicate Roll Number: "
                        + student.getRollNumber()
                );
            }

            // Check duplicate ID in database
            if (studentRepository.existsById(student.getId())) {

                throw new DuplicateStudentException(
                    "Student ID already exists: "
                        + student.getId()
                );
            }

            // Check duplicate roll number in database
            if (studentRepository.existsByRollNumberIgnoreCase(
                student.getRollNumber())) {

                throw new DuplicateStudentException(
                    "Roll Number already exists: "
                        + student.getRollNumber()
                );
            }
        }

        // Insert students after successful validation
        for (Student student : newStudents) {

            entityManager.persist(student);
        }

        studentRepository.flush();

        return newStudents;
    }


    // 9. Update complete student information - PUT
    @Transactional
    public Student updateStudent(
        Integer id,
        Student updatedStudent) {

        validateStudent(updatedStudent, false);

        Student existingStudent = getStudentById(id);

        // Check duplicate roll number excluding current student
        if (studentRepository
            .existsByRollNumberIgnoreCaseAndIdNot(
                updatedStudent.getRollNumber(),
                id
            )) {

            throw new DuplicateStudentException(
                "Roll Number already exists: "
                    + updatedStudent.getRollNumber()
            );
        }

        // Update all editable fields
        existingStudent.setName(updatedStudent.getName());

        existingStudent.setDepartment(
            updatedStudent.getDepartment()
        );

        existingStudent.setRollNumber(
            updatedStudent.getRollNumber()
        );

        return studentRepository.saveAndFlush(existingStudent);
    }


    // 10. Partially update student information - PATCH
    @Transactional
    public Student patchStudent(
        Integer id,
        Student updatedStudent) {

        Student existingStudent = getStudentById(id);

        // Check whether any editable field is provided
        if (updatedStudent == null
            || (updatedStudent.getName() == null
            && updatedStudent.getDepartment() == null
            && updatedStudent.getRollNumber() == null)) {

            throw new InvalidStudentException(
                "No fields provided for update"
            );
        }

        // Validate provided name
        if (updatedStudent.getName() != null
            && updatedStudent.getName().isBlank()) {

            throw new InvalidStudentException(
                "Student name cannot be empty"
            );
        }

        // Validate provided department
        if (updatedStudent.getDepartment() != null
            && updatedStudent.getDepartment().isBlank()) {

            throw new InvalidStudentException(
                "Department cannot be empty"
            );
        }

        // Validate provided roll number
        if (updatedStudent.getRollNumber() != null
            && updatedStudent.getRollNumber().isBlank()) {

            throw new InvalidStudentException(
                "Roll Number cannot be empty"
            );
        }

        // Check duplicate roll number
        if (updatedStudent.getRollNumber() != null
            && studentRepository
            .existsByRollNumberIgnoreCaseAndIdNot(
                updatedStudent.getRollNumber(),
                id
            )) {

            throw new DuplicateStudentException(
                "Roll Number already exists: "
                    + updatedStudent.getRollNumber()
            );
        }

        // Update name if provided
        if (updatedStudent.getName() != null) {

            existingStudent.setName(updatedStudent.getName());
        }

        // Update department if provided
        if (updatedStudent.getDepartment() != null) {

            existingStudent.setDepartment(
                updatedStudent.getDepartment()
            );
        }

        // Update roll number if provided
        if (updatedStudent.getRollNumber() != null) {

            existingStudent.setRollNumber(
                updatedStudent.getRollNumber()
            );
        }

        return studentRepository.saveAndFlush(existingStudent);
    }


    // 11. Delete a single student
    @Transactional
    public void deleteStudent(Integer id) {

        Student existingStudent = getStudentById(id);

        studentRepository.delete(existingStudent);
    }


    // 12. Delete multiple students
    @Transactional
    public void deleteStudents(List<Integer> ids) {

        // Validate student ID list
        if (ids == null
            || ids.isEmpty()
            || ids.contains(null)) {

            throw new InvalidStudentException(
                "Student IDs cannot be empty"
            );
        }

        List<Student> existingStudents =
            studentRepository.findAllById(ids);

        // Check whether any matching students exist
        if (existingStudents.isEmpty()) {

            throw new StudentNotFoundException(
                "No matching students found"
            );
        }

        studentRepository.deleteAll(existingStudents);
    }


    // 13. Common student validation method
    private void validateStudent(
        Student student,
        boolean requireId) {

        if (student == null

            || (requireId
            && (student.getId() == null
            || student.getId() <= 0))

            || student.getName() == null
            || student.getName().isBlank()

            || student.getDepartment() == null
            || student.getDepartment().isBlank()

            || student.getRollNumber() == null
            || student.getRollNumber().isBlank()) {

            throw new InvalidStudentException(

                requireId
                    ? "Invalid student details"
                    : "Student details cannot be empty"
            );
        }
    }
}
