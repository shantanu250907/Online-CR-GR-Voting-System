package com.example.votingapp.controller;

import com.example.votingapp.model.Candidate;
import com.example.votingapp.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/candidates")
public class CandidateController {

    @Autowired
    private CandidateRepository candidateRepository;

    @GetMapping
    public List<Candidate> getAllCandidates() {
        return candidateRepository.findAll();
    }

    @GetMapping("/election/{electionId}")
    public List<Candidate> getCandidatesByElection(@PathVariable String electionId) {
        return candidateRepository.findByElectionId(electionId);
    }

    @PostMapping
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        return candidateRepository.save(candidate);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Candidate> updateCandidate(@PathVariable String id, @RequestBody Candidate candidateDetails) {
        return candidateRepository.findById(id).map(candidate -> {
            candidate.setName(candidateDetails.getName());
            candidate.setStudentId(candidateDetails.getStudentId());
            candidate.setAbout(candidateDetails.getAbout());
            candidate.setManifesto(candidateDetails.getManifesto());
            candidate.setElectionId(candidateDetails.getElectionId());
            return ResponseEntity.ok(candidateRepository.save(candidate));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCandidate(@PathVariable String id) {
        candidateRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
