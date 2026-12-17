package com.example.votingapp.controller;

import com.example.votingapp.model.Election;
import com.example.votingapp.repository.ElectionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/elections")
public class ElectionController {

    @Autowired
    private ElectionRepository electionRepository;

    @GetMapping
    public List<Election> getAllElections() {
        return electionRepository.findAll();
    }

    @GetMapping("/active")
    public List<Election> getActiveElections() {
        return electionRepository.findByActive(true);
    }

    @PostMapping
    public Election createElection(@RequestBody Election election) {
        election.setActive(false); // By default inactive
        return electionRepository.save(election);
    }

    @PutMapping("/{id}/toggle-status")
    public ResponseEntity<Election> toggleElectionStatus(@PathVariable String id) {
        return electionRepository.findById(id).map(election -> {
            boolean newStatus = !election.isActive();
            
            if (newStatus) {
                // Deactivate all other elections so only one is active at a time
                List<Election> all = electionRepository.findAll();
                all.forEach(e -> e.setActive(false));
                electionRepository.saveAll(all);
            }
            
            election.setActive(newStatus);
            return ResponseEntity.ok(electionRepository.save(election));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public void deleteElection(@PathVariable String id) {
        electionRepository.deleteById(id);
    }
}
