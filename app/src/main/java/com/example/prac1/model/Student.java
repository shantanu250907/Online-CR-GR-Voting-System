package com.example.prac1.model;

import com.google.gson.annotations.SerializedName;

public class Student {
    @SerializedName("id")
    private String id;
    private String studentId;
    private String name;
    private String password;
    private String department;
    private String division;
    private boolean eligible;

    public Student() {}

    public Student(String studentId, String name, String password, String department, String division, boolean eligible) {
        this.studentId = studentId;
        this.name = name;
        this.password = password;
        this.department = department;
        this.division = division;
        this.eligible = eligible;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }
    public boolean isEligible() { return eligible; }
    public void setEligible(boolean eligible) { this.eligible = eligible; }
}
