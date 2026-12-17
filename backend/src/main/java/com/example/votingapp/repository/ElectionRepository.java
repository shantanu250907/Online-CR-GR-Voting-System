package com.example.votingapp.repository;

import com.example.votingapp.model.Election;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface ElectionRepository extends MongoRepository<Election, String> {
    List<Election> findByActive(boolean active);
}
