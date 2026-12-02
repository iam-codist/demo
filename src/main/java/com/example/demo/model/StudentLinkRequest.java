package com.example.demo.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "student_link_requests")
public class StudentLinkRequest {
    public enum Status { PENDING, APPROVED, REJECTED }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "roll_number", nullable = false, length = 255)
    private String rollNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private Status status = Status.PENDING;

    @Column(name = "submitted_at", nullable = false)
    private Instant submittedAt = Instant.now();

    protected StudentLinkRequest() {}

    public StudentLinkRequest(User user, String rollNumber) {
        this.user = user;
        this.rollNumber = rollNumber;
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public String getRollNumber() { return rollNumber; }
    public Status getStatus() { return status; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void approve() { status = Status.APPROVED; }
    public void reject() { status = Status.REJECTED; }
}
