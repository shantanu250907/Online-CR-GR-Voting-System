package com.example.votingapp.controller;

import com.example.votingapp.model.Candidate;
import com.example.votingapp.model.Student;
import com.example.votingapp.model.Vote;
import com.example.votingapp.repository.CandidateRepository;
import com.example.votingapp.repository.StudentRepository;
import com.example.votingapp.repository.VoteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class VotingController {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private VoteRepository voteRepository;

    @PostMapping("/login/student")
    public ResponseEntity<?> loginStudent(@RequestBody String studentId) {
        // Remove quotes if present
        studentId = studentId.replace("\"", "");
        Optional<Student> student = studentRepository.findByStudentId(studentId);
        if (student.isPresent()) {
            if (student.get().isEligible()) {
                return ResponseEntity.ok(student.get());
            } else {
                return ResponseEntity.status(403).body("Student not eligible to vote");
            }
        }
        return ResponseEntity.status(404).body("Student not found");
    }

    @GetMapping("/candidates/{electionId}")
    public List<Candidate> getCandidates(@PathVariable String electionId) {
        return candidateRepository.findByElectionId(electionId);
    }

    @PostMapping("/vote")
    public ResponseEntity<?> castVote(@RequestBody Vote vote) {
        if (voteRepository.existsByStudentIdAndElectionId(vote.getStudentId(), vote.getElectionId())) {
            return ResponseEntity.status(409).body("Vote already cast for this election");
        }
        vote.setTimestamp(System.currentTimeMillis());
        voteRepository.save(vote);
        return ResponseEntity.ok("Vote cast successfully");
    }

    @GetMapping("/votes/count")
    public long getTotalVotesCount() {
        return voteRepository.count();
    }

    @GetMapping("/vote/check")
    public boolean checkVoteStatus(@RequestParam String studentId, @RequestParam String electionId) {
        return voteRepository.existsByStudentIdAndElectionId(studentId, electionId);
    }
    
    // Admin Endpoints
    @GetMapping("/admin/students")
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @PostMapping("/admin/students")
    public Student addStudent(@RequestBody Student student) {
        return studentRepository.save(student);
    }

    @PostMapping("/admin/candidates")
    public Candidate addCandidate(@RequestBody Candidate candidate) {
        return candidateRepository.save(candidate);
    }

    @GetMapping("/results/{electionId}")
    public List<com.example.votingapp.model.CandidateResult> getResults(@PathVariable String electionId) {
        List<Candidate> candidates = candidateRepository.findByElectionId(electionId);
        java.util.List<com.example.votingapp.model.CandidateResult> results = new java.util.ArrayList<>();
        
        long totalVotes = voteRepository.countByElectionId(electionId);
        
        for (Candidate c : candidates) {
            long count = voteRepository.countByCandidateIdAndElectionId(c.getCandidateId(), electionId);
            int percentage = totalVotes > 0 ? (int) (count * 100 / totalVotes) : 0;
            results.add(new com.example.votingapp.model.CandidateResult(c.getName(), (int) count, percentage));
        }
        return results;
    }
}
