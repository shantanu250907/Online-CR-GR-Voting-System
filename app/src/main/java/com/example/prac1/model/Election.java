package com.example.prac1.model;

import com.google.gson.annotations.SerializedName;

public class Election {
    @SerializedName("id")
    private String id;
    private String title;
    private String description;
    private long startDate;
    private long endDate;
    private boolean active;
    private boolean resultsPublished;

    public Election() {}

    public Election(String title, String description, long startDate, long endDate, boolean active) {
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
        this.resultsPublished = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getElectionId() { return id; }
    public void setElectionId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public long getStartDate() { return startDate; }
    public long getEndDate() { return endDate; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isResultsPublished() { return resultsPublished; }
    public void setResultsPublished(boolean resultsPublished) { this.resultsPublished = resultsPublished; }
}
