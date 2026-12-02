package com.example.demo.service;

import com.example.demo.dto.response.AccountCandidate;
import com.example.demo.dto.response.StudentResponse;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.mapper.StudentMapper;
import com.example.demo.model.Student;
import com.example.demo.model.StudentLinkRequest.Status;
import com.example.demo.model.User;
import com.example.demo.repository.StudentLinkRequestRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentAccountService {
    private final StudentRepository students;
    private final UserRepository users;
    private final StudentLinkRequestRepository requests;

    public StudentAccountService(StudentRepository students, UserRepository users, StudentLinkRequestRepository requests) {
        this.students = students;
        this.users = users;
        this.requests = requests;
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_LINK')")
    public List<StudentResponse> unlinkedStudents() {
        return students.findByUserIsNull().stream().map(StudentMapper::toResponse).toList();
    }

    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_LINK')")
    public List<AccountCandidate> unlinkedUsers() {
        return users.findEligibleUnlinkedStudents();
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_LINK')")
    public void link(Integer studentId, Long userId) {
        // All operations that need both locks take the account lock first.
        User account = lockedUser(userId);
        Student student = lockedStudent(studentId);
        if (student.getUser() != null) {
            if (student.getUser().getId().equals(userId)) {
                resolvePendingRequest(userId, student.getRollNumber());
                return;
            }
            throw new ConflictException("Unlink the existing account from this student before reassignment");
        }
        if (!account.isEnabled() || account.getRoles().stream().noneMatch(role -> role.getName().equals("STUDENT"))) {
            throw new ConflictException("Linking requires an enabled account with the STUDENT role");
        }
        if (students.existsByUser_Id(userId)) {
            throw new ConflictException("This account is already linked to another academic record");
        }
        student.setUser(account);
        students.flush();
        resolvePendingRequest(userId, student.getRollNumber());
    }

    private void resolvePendingRequest(Long userId, String rollNumber) {
        requests.findByUser_IdAndStatus(userId, Status.PENDING).ifPresent(request -> {
            if (request.getRollNumber().equalsIgnoreCase(rollNumber)) request.approve();
            else request.reject();
        });
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_UNLINK')")
    public void unlink(Integer studentId) {
        lockedStudent(studentId).setUser(null);
    }

    @Transactional
    @PreAuthorize("hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_UNLINK')")
    public void unlinkByUser(Long userId) {
        lockedUser(userId);
        students.unlinkUser(userId);
    }

    private User lockedUser(Long id) {
        return users.lockById(id).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private Student lockedStudent(Integer id) {
        return students.lockById(id).orElseThrow(() -> new StudentNotFoundException("Student not found"));
    }
}
