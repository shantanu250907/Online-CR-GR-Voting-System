package com.example.prac1.api;

public class VoteRequest {
    public String studentId;
    public String candidateId;
    public String electionId;

    public VoteRequest(String studentId, String candidateId, String electionId) {
        this.studentId = studentId;
        this.candidateId = candidateId;
        this.electionId = electionId;
    }
}
