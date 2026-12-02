package com.example.demo.dto.response;

import com.example.demo.model.StudentLinkRequest;
import com.example.demo.model.StudentLinkRequest.Status;
import java.time.Instant;

public record StudentLinkRequestResponse(Long id, String username, String email, String rollNumber,
                                         Status status, Instant submittedAt) {
    public static StudentLinkRequestResponse from(StudentLinkRequest request) {
        return new StudentLinkRequestResponse(request.getId(), request.getUser().getUsername(),
            request.getUser().getEmail(), request.getRollNumber(), request.getStatus(), request.getSubmittedAt());
    }
}
