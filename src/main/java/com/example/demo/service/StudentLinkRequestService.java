package com.example.demo.service;

import com.example.demo.dto.response.StudentLinkRequestResponse;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.InvalidUserException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.StudentNotFoundException;
import com.example.demo.model.StudentLinkRequest;
import com.example.demo.model.StudentLinkRequest.Status;
import com.example.demo.repository.StudentLinkRequestRepository;
import com.example.demo.repository.StudentRepository;
import com.example.demo.repository.UserRepository;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class StudentLinkRequestService {
    private static final String CAN_REVIEW = "hasRole('ADMIN') and hasAuthority('perm:STUDENT_ACCOUNT_LINK')";

    private final StudentLinkRequestRepository requests;
    private final UserRepository users;
    private final StudentRepository students;
    private final StudentAccountService mapping;

    public StudentLinkRequestService(StudentLinkRequestRepository requests, UserRepository users,
                                     StudentRepository students, StudentAccountService mapping) {
        this.requests = requests;
        this.users = users;
        this.students = students;
        this.mapping = mapping;
    }

    @Transactional
    @PreAuthorize("hasRole('STUDENT') and hasAuthority('perm:PROFILE_READ')")
    public StudentLinkRequestResponse submit(String username, String input) {
        String rollNumber = input == null ? "" : input.trim();
        if (rollNumber.isEmpty() || rollNumber.length() > 255 || rollNumber.chars().anyMatch(Character::isISOControl)) {
            throw new InvalidUserException("Enter a valid roll number");
        }
        var user = users.lockByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (!user.isEnabled() || user.getRoles().stream().noneMatch(role -> role.getName().equals("STUDENT"))) {
            throw new ConflictException("An active student account is required");
        }
        if (students.existsByUser_Id(user.getId())) {
            throw new ConflictException("Your account already has a linked academic record");
        }
        var pending = requests.findByUser_IdAndStatus(user.getId(), Status.PENDING);
        if (pending.isPresent()) {
            var request = pending.get();
            if (request.getRollNumber().equalsIgnoreCase(rollNumber)) return StudentLinkRequestResponse.from(request);
            throw new ConflictException("You already have a request awaiting review");
        }
        return StudentLinkRequestResponse.from(requests.save(new StudentLinkRequest(user, rollNumber)));
    }

    @PreAuthorize(CAN_REVIEW)
    public List<StudentLinkRequestResponse> pending() {
        return requests.findAllByStatusOrderByIdAsc(Status.PENDING).stream().map(StudentLinkRequestResponse::from).toList();
    }

    @Transactional
    @PreAuthorize(CAN_REVIEW)
    public void approve(Long requestId, Integer studentId) {
        if (studentId == null || studentId <= 0) throw new InvalidUserException("Select an academic record");
        var request = lockForReview(requestId);
        var student = students.lockById(studentId).orElseThrow(() -> new StudentNotFoundException("Student not found"));
        Long userId = request.getUser().getId();
        if (request.getStatus() == Status.APPROVED && student.getUser() != null && student.getUser().getId().equals(userId)) return;
        if (request.getStatus() != Status.PENDING) throw new ConflictException("This request has already been reviewed");
        if (!student.getRollNumber().equalsIgnoreCase(request.getRollNumber())) {
            throw new ConflictException("The selected academic record does not match the requested roll number");
        }
        mapping.link(studentId, userId);
    }

    @Transactional
    @PreAuthorize(CAN_REVIEW)
    public void reject(Long requestId) {
        var request = lockForReview(requestId);
        if (request.getStatus() == Status.REJECTED) return;
        if (request.getStatus() != Status.PENDING) throw new ConflictException("This request has already been reviewed");
        request.reject();
    }

    private StudentLinkRequest lockForReview(Long requestId) {
        Long userId = requests.findRequesterId(requestId).orElseThrow(this::requestNotFound);
        // Use the same account lock as manual linking and submission before reading the decision state.
        users.lockById(userId).orElseThrow(this::requestNotFound);
        return requests.findById(requestId).orElseThrow(this::requestNotFound);
    }

    private ResourceNotFoundException requestNotFound() {
        return new ResourceNotFoundException("Link request not found");
    }
}
