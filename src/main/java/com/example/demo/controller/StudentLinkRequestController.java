package com.example.demo.controller;

import com.example.demo.dto.response.StudentLinkRequestResponse;
import com.example.demo.service.StudentLinkRequestService;
import java.security.Principal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class StudentLinkRequestController {
    public record Submission(String rollNumber) {}
    public record Approval(Integer studentId) {}

    private final StudentLinkRequestService requests;

    public StudentLinkRequestController(StudentLinkRequestService requests) { this.requests = requests; }

    @PostMapping("/profile/link-requests")
    public StudentLinkRequestResponse submit(Principal caller, @RequestBody Submission submission) {
        return requests.submit(caller.getName(), submission.rollNumber());
    }

    @GetMapping("/admin/student-link-requests")
    public List<StudentLinkRequestResponse> pending() { return requests.pending(); }

    @PutMapping("/admin/student-link-requests/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(@PathVariable Long id, @RequestBody Approval approval) { requests.approve(id, approval.studentId()); }

    @PutMapping("/admin/student-link-requests/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(@PathVariable Long id) { requests.reject(id); }
}
