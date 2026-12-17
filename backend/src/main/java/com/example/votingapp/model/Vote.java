package com.example.votingapp.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "votes")
@CompoundIndex(name = "student_election_idx", def = "{'studentId': 1, 'electionId': 1}", unique = true)
public class Vote {
    @Id
    private String id;
    private String studentId;
    private String candidateId;
    private String electionId;
    private long timestamp;
}
