package com.example.prac1.model;

public class CandidateResult {
    private String candidateName;
    private int voteCount;
    private int percentage;

    public CandidateResult() {}

    public CandidateResult(String candidateName, int voteCount, int percentage) {
        this.candidateName = candidateName;
        this.voteCount = voteCount;
        this.percentage = percentage;
    }

    public String getCandidateName() { return candidateName; }
    public int getVoteCount() { return voteCount; }
    public int getPercentage() { return percentage; }
}
