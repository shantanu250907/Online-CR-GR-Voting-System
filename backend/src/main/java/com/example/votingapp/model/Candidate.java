package com.example.votingapp.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "candidates")
public class Candidate {
    @Id
    private String id;
    private String name;
    private String studentId;
    private String department;
    private String division;
    private String about;
    private String manifesto;
    private String electionId;
}
