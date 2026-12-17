package com.example.votingapp.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CandidateResult {
    private String candidateName;
    private int voteCount;
    private int percentage;
}
