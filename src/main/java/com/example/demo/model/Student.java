package com.example.demo.model;

public class Student {
    private int id;
    private String name;
    private String department;
    private String rollNumber;

    public Student(int id, String name, String department, String rollNumber) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.rollNumber = rollNumber;
    }

    // Getters
    public int getId() {
        return id;
    }
    public String getName() {
        return name;
    }
    public String getDepartment() {
        return department;
    }
    public String getRollNumber() {
        return rollNumber;
    }

    // Setters
    public void setId(int id) {
        this.id = id;
    }
    public void setName(String name) {
        this.name = name;
    }
    public void setDepartment(String department) {
        this.department = department;
    }
    public void setRollNumber(String rollNumber) {
        this.rollNumber = rollNumber;
    }
}
