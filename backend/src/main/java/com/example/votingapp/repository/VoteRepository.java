package com.example.votingapp.repository;

import com.example.votingapp.model.Vote;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface VoteRepository extends MongoRepository<Vote, String> {
    boolean existsByStudentIdAndElectionId(String studentId, String electionId);
    List<Vote> findByElectionId(String electionId);
    long countByElectionId(String electionId);
    long countByCandidateIdAndElectionId(String candidateId, String electionId);
}
