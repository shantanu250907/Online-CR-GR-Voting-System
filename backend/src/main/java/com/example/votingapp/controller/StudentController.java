package com.example.votingapp.controller;

import com.example.votingapp.model.Student;
import com.example.votingapp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    @Autowired
    private StudentRepository studentRepository;

    @PostMapping("/login")
    public ResponseEntity<?> loginStudent(@RequestBody com.example.votingapp.model.LoginRequest loginRequest) {
        String studentId = loginRequest.getStudentId().toUpperCase().trim();
        String password = loginRequest.getPassword();

        Optional<Student> student = studentRepository.findByStudentId(studentId);
        if (student.isPresent()) {
            Student s = student.get();
            if (s.getPassword() != null && s.getPassword().equals(password)) {
                if (s.isEligible()) {
                    return ResponseEntity.ok(s);
                } else {
                    return ResponseEntity.status(403).body("Student not eligible to vote");
                }
            } else {
                return ResponseEntity.status(401).body("Invalid Password");
            }
        }
        return ResponseEntity.status(404).body("Student not found");
    }

    @GetMapping
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    @PostMapping("/register")
    public ResponseEntity<?> registerStudent(@RequestBody Student student) {
        if (studentRepository.findByStudentId(student.getStudentId()).isPresent()) {
            return ResponseEntity.status(409).body("Student already registered");
        }
        return ResponseEntity.ok(studentRepository.save(student));
    }

    @PutMapping("/{id}/eligibility")
    public ResponseEntity<?> updateEligibility(@PathVariable String id, @RequestParam boolean eligible) {
        return studentRepository.findById(id).map(student -> {
            student.setEligible(eligible);
            studentRepository.save(student);
            return ResponseEntity.ok("Eligibility updated");
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteStudent(@PathVariable String id) {
        studentRepository.deleteById(id);
        return ResponseEntity.ok("Student deleted successfully");
    }
}
