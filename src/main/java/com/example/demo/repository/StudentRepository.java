package com.example.demo.repository;

import com.example.demo.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentRepository
    extends JpaRepository<Student, Integer> {

    // Filter students by department
    List<Student> findByDepartmentIgnoreCase(
        String department);

    // Filter by department and ID range
    List<Student> findByDepartmentIgnoreCaseAndIdBetween(
        String department, Integer minId, Integer maxId);

    // Find student by department and ID
    Optional<Student> findByDepartmentIgnoreCaseAndId(
        String department, Integer id);

    // Find students by department and name
    List<Student> findByDepartmentIgnoreCaseAndNameIgnoreCase(
        String department, String name);

    // Check duplicate roll number
    boolean existsByRollNumberIgnoreCase(
        String rollNumber);

    // Check duplicate roll number excluding current student
    boolean existsByRollNumberIgnoreCaseAndIdNot(
        String rollNumber, Integer id);
}
