package com.example.prac1.model;

import com.google.gson.annotations.SerializedName;

public class Candidate {
    @SerializedName("id")
    private String id;
    private String name;
    private String studentId;
    private String department;
    private String division;
    private String about;
    private String manifesto;
    private String electionId;

    public Candidate() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCandidateId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    public String getDivision() { return division; }
    public void setDivision(String division) { this.division = division; }
    public String getAbout() { return about; }
    public void setAbout(String about) { this.about = about; }
    public String getManifesto() { return manifesto; }
    public void setManifesto(String manifesto) { this.manifesto = manifesto; }
    public String getElectionId() { return electionId; }
    public void setElectionId(String electionId) { this.electionId = electionId; }
}
