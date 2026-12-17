package com.example.prac1.model;

import com.google.gson.annotations.SerializedName;

public class Vote {
    @SerializedName("id")
    private String id;
    private String studentId;
    private String candidateId;
    private String electionId;
    private long timestamp;

    public Vote() {}

    public Vote(String studentId, String candidateId, String electionId) {
        this.studentId = studentId;
        this.candidateId = candidateId;
        this.electionId = electionId;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCandidateId() { return candidateId; }
    public void setCandidateId(String candidateId) { this.candidateId = candidateId; }
    public String getElectionId() { return electionId; }
    public void setElectionId(String electionId) { this.electionId = electionId; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
