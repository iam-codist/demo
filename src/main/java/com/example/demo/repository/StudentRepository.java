package com.example.demo.repository;

import com.example.demo.model.Student;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface StudentRepository
    extends JpaRepository<Student, Integer> {

    Optional<Student> findByUser_Id(Long userId);

    Optional<Student> findByUser_Username(String username);
    boolean existsByUser_Id(Long userId);
    List<Student> findByUserIsNull();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update Student s set s.user = null where s.user.id = :userId")
    void unlinkUser(Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from Student s where s.id = :id")
    Optional<Student> lockById(Integer id);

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
