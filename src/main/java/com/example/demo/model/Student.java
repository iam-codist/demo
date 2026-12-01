package com.example.demo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "students")
public class Student {
    @Id
    private Integer id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String department;
    @Column(
        name = "roll_number",
        nullable = false,
        unique = true
    )
    private String rollNumber;

    @OneToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "user_id", nullable = true, unique = true)
    private User user;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public Student() {
    }
    public Student(Integer id, String name,
                   String department, String rollNumber) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.rollNumber = rollNumber;
    }
    public Integer getId() {
        return id;
    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getDepartment() {
        return department;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public String getRollNumber() {
        return rollNumber;
    }
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }
}
