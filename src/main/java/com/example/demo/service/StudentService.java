
package com.example.demo.service;

import com.example.demo.model.Student;
import com.example.demo.repository.StudentRepository;

import jakarta.persistence.EntityManager;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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


    // ==========================================
    // 1. GET ALL STUDENTS
    // ==========================================

    public List<Student> getStudents() {

        return studentRepository.findAll();
    }


    // ==========================================
    // 2. GET STUDENT BY ID
    // ==========================================

    public Student getStudentById(Integer id) {

        return studentRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found"
                )
            );
    }


    // ==========================================
    // 3. FILTER STUDENTS BY DEPARTMENT
    // ==========================================

    public List<Student> filterStudents(
        String department) {

        return studentRepository
            .findByDepartmentIgnoreCase(department);
    }


    // ==========================================
    // 4. MULTIPLE REQUEST PARAMETERS
    // ==========================================

    public List<Student> searchStudents(
        String department,
        Integer minId,
        Integer maxId) {

        return studentRepository
            .findByDepartmentIgnoreCaseAndIdBetween(
                department, minId, maxId
            );
    }


    // ==========================================
    // 5. MULTIPLE PATH VARIABLES
    // ==========================================

    public Student getDepartmentStudent(
        String department, Integer id) {

        return studentRepository
            .findByDepartmentIgnoreCaseAndId(
                department, id
            )
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Student not found"
                )
            );
    }


    // ==========================================
    // 6. PATH VARIABLE + REQUEST PARAMETER
    // ==========================================

    public List<Student> getStudentsByDepartment(
        String department, String name) {

        if (name == null) {

            return studentRepository
                .findByDepartmentIgnoreCase(
                    department
                );
        }

        return studentRepository
            .findByDepartmentIgnoreCaseAndNameIgnoreCase(
                department, name
            );
    }


    // ==========================================
    // 7. ADD INDIVIDUAL STUDENT
    // ==========================================

    @Transactional
    public Student addStudent(Student student) {

        validateStudent(student, true);

        // Duplicate ID validation
        if (studentRepository.existsById(
            student.getId())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Student ID already exists"
            );
        }

        // Duplicate roll number validation
        if (studentRepository
            .existsByRollNumberIgnoreCase(
                student.getRollNumber())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Roll Number already exists"
            );
        }

        // Strict INSERT for manually assigned IDs
        entityManager.persist(student);

        studentRepository.flush();

        return student;
    }


    // ==========================================
    // 8. ADD MULTIPLE STUDENTS
    // ==========================================

    @Transactional
    public List<Student> addStudents(
        List<Student> newStudents) {

        if (newStudents == null ||
            newStudents.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Student list cannot be empty"
            );
        }

        Set<Integer> ids = new HashSet<>();
        Set<String> rollNumbers = new HashSet<>();

        // Validate all students before insertion
        for (Student student : newStudents) {

            validateStudent(student, true);

            // Check duplicate within request
            // and existing database records
            if (!ids.add(student.getId()) ||
                studentRepository.existsById(
                    student.getId())) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate Student ID: "
                        + student.getId()
                );
            }

            String rollNumber =
                student.getRollNumber()
                    .toLowerCase(Locale.ROOT);

            if (!rollNumbers.add(rollNumber) ||
                studentRepository
                    .existsByRollNumberIgnoreCase(
                        student.getRollNumber())) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Duplicate Roll Number: "
                        + student.getRollNumber()
                );
            }
        }

        // Insert after successful validation
        for (Student student : newStudents) {

            entityManager.persist(student);
        }

        studentRepository.flush();

        return newStudents;
    }


    // ==========================================
    // 9. UPDATE STUDENT - PUT
    // ==========================================

    @Transactional
    public Student updateStudent(
        Integer id, Student updatedStudent) {

        // Validate all editable properties
        validateStudent(updatedStudent, false);

        // Find existing student
        Student existingStudent = getStudentById(id);

        // Check duplicate roll number
        if (studentRepository
            .existsByRollNumberIgnoreCaseAndIdNot(
                updatedStudent.getRollNumber(), id)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Roll Number already exists"
            );
        }

        // Update all editable properties
        existingStudent.setName(
            updatedStudent.getName());

        existingStudent.setDepartment(
            updatedStudent.getDepartment());

        existingStudent.setRollNumber(
            updatedStudent.getRollNumber());

        return studentRepository
            .saveAndFlush(existingStudent);
    }


    // ==========================================
    // 10. PARTIAL UPDATE - PATCH
    // ==========================================

    @Transactional
    public Student patchStudent(
        Integer id, Student updatedStudent) {

        Student existingStudent = getStudentById(id);

        // Check empty request
        if (updatedStudent == null ||
            (updatedStudent.getName() == null &&
                updatedStudent.getDepartment() == null &&
                updatedStudent.getRollNumber() == null)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "No fields provided for update"
            );
        }

        // Validate name
        if (updatedStudent.getName() != null &&
            updatedStudent.getName().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Name cannot be empty"
            );
        }

        // Validate department
        if (updatedStudent.getDepartment() != null &&
            updatedStudent.getDepartment().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Department cannot be empty"
            );
        }

        // Validate roll number
        if (updatedStudent.getRollNumber() != null) {

            if (updatedStudent.getRollNumber()
                .isBlank()) {

                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Roll Number cannot be empty"
                );
            }

            if (studentRepository
                .existsByRollNumberIgnoreCaseAndIdNot(
                    updatedStudent.getRollNumber(),
                    id)) {

                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Roll Number already exists"
                );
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

        return studentRepository
            .saveAndFlush(existingStudent);
    }


    // ==========================================
    // 11. DELETE INDIVIDUAL STUDENT
    // ==========================================

    @Transactional
    public void deleteStudent(Integer id) {

        Student student = getStudentById(id);

        studentRepository.delete(student);
    }


    // ==========================================
    // 12. DELETE MULTIPLE STUDENTS
    // ==========================================

    @Transactional
    public void deleteStudents(List<Integer> ids) {

        if (ids == null || ids.isEmpty() ||
            ids.stream().anyMatch(id -> id == null)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Student IDs cannot be empty"
            );
        }

        List<Student> matchedStudents =
            studentRepository.findAllById(ids);

        if (matchedStudents.isEmpty()) {

            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "No matching students found"
            );
        }

        studentRepository.deleteAll(matchedStudents);
    }


    // ==========================================
    // REUSABLE INPUT VALIDATION
    // ==========================================

    private void validateStudent(
        Student student, boolean requireId) {

        if (student == null ||

            (requireId &&
                (student.getId() == null ||
                    student.getId() <= 0)) ||

            student.getName() == null ||
            student.getName().isBlank() ||

            student.getDepartment() == null ||
            student.getDepartment().isBlank() ||

            student.getRollNumber() == null ||
            student.getRollNumber().isBlank()) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                requireId
                    ? "Invalid student details"
                    : "Student details cannot be empty"
            );
        }
    }
}
