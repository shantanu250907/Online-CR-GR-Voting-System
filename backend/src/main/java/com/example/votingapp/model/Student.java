package com.example.votingapp.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Data
@Document(collection = "students")
public class Student {
    @Id
    private String id;
    private String studentId; // e.g., DSB01
    private String name;
    private String password;
    private String department;
    private String division;
    private boolean eligible;
}
