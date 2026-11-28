package com.example.demo.model;

public class Student {

    private Integer id;
    private String name;
    private String department;
    private String rollNumber;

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
