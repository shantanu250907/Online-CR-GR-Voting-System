package com.example.prac1;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prac1.adapter.StudentAdapter;
import com.example.prac1.model.Student;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageStudentsActivity extends AppCompatActivity {

    private RecyclerView rvStudents;
    private StudentAdapter adapter;
    private FloatingActionButton fabAddStudent;
    private List<Student> studentList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_students);

        db = FirebaseFirestore.getInstance();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        rvStudents = findViewById(R.id.rvStudents);
        fabAddStudent = findViewById(R.id.fabAddStudent);
        rvStudents.setLayoutManager(new LinearLayoutManager(this));

        studentList = new ArrayList<>();
        adapter = new StudentAdapter(studentList);
        rvStudents.setAdapter(adapter);

        loadStudentsFromFirebase();
        loadVotedStudents();

        fabAddStudent.setOnClickListener(v -> showAddStudentDialog());
    }

    private void loadVotedStudents() {
        // First fetch all elections to map their IDs to titles
        db.collection("elections").get().addOnCompleteListener(eTask -> {
            java.util.Map<String, String> electionMap = new java.util.HashMap<>();
            if (eTask.isSuccessful() && eTask.getResult() != null) {
                for (QueryDocumentSnapshot doc : eTask.getResult()) {
                    electionMap.put(doc.getId(), doc.getString("title"));
                }
            }

            // Then fetch votes
            db.collection("votes").get().addOnCompleteListener(vTask -> {
                if (vTask.isSuccessful() && vTask.getResult() != null) {
                    java.util.Map<String, String> votedDetails = new java.util.HashMap<>();
                    for (QueryDocumentSnapshot doc : vTask.getResult()) {
                        String sId = doc.getString("studentId");
                        String eId = doc.getString("electionId");
                        if (sId != null && eId != null) {
                            String eTitle = electionMap.getOrDefault(eId, "Unknown Election");
                            
                            // Append if multiple elections
                            if (votedDetails.containsKey(sId)) {
                                String existing = votedDetails.get(sId);
                                if (!existing.contains(eTitle)) { // Avoid duplicates
                                    votedDetails.put(sId, existing + ", " + eTitle);
                                }
                            } else {
                                votedDetails.put(sId, eTitle);
                            }
                        }
                    }
                    adapter.setVotedDetails(votedDetails);
                }
            });
        });
    }

    private void loadStudentsFromFirebase() {
        db.collection("students").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                studentList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Student s = document.toObject(Student.class);
                    // For Firebase, we often use the document ID as the unique identifier
                    if (s.getStudentId() == null) {
                        s.setStudentId(document.getId());
                    }
                    studentList.add(s);
                }
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Error loading students: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddStudentDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Add New Student");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 0);

        final android.widget.EditText inputName = new android.widget.EditText(this);
        inputName.setHint("Student Name");
        layout.addView(inputName);

        final android.widget.EditText inputId = new android.widget.EditText(this);
        inputId.setHint("Roll Number (e.g. DS121)");
        layout.addView(inputId);

        final android.widget.EditText inputDiv = new android.widget.EditText(this);
        inputDiv.setHint("Division (e.g. B)");
        layout.addView(inputDiv);

        final android.widget.EditText inputPassword = new android.widget.EditText(this);
        inputPassword.setHint("Password");
        inputPassword.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        layout.addView(inputPassword);

        builder.setView(layout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString().trim();
            String id = inputId.getText().toString().trim().toUpperCase();
            String div = inputDiv.getText().toString().trim();
            String password = inputPassword.getText().toString().trim();
            
            if (!name.isEmpty() && !id.isEmpty() && !password.isEmpty()) {
                Student newStudent = new Student(id, name, password, "Data Science", div, true);
                
                db.collection("students").document(id).set(newStudent)
                    .addOnSuccessListener(aVoid -> {
                        loadStudentsFromFirebase();
                        Toast.makeText(ManageStudentsActivity.this, "Student added to Firebase!", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(ManageStudentsActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    public void deleteStudent(Student student) {
        String docId = student.getStudentId();
        if (docId == null) return;
        
        db.collection("students").document(docId).delete()
            .addOnSuccessListener(aVoid -> {
                // Also delete all votes cast by this student to keep stats accurate
                db.collection("votes").whereEqualTo("studentId", docId).get()
                    .addOnSuccessListener(queryDocumentSnapshots -> {
                        if (!queryDocumentSnapshots.isEmpty()) {
                            com.google.firebase.firestore.WriteBatch batch = db.batch();
                            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                                batch.delete(doc.getReference());
                            }
                            batch.commit().addOnSuccessListener(v -> {
                                Toast.makeText(ManageStudentsActivity.this, "Student and their votes deleted!", Toast.LENGTH_SHORT).show();
                            });
                        } else {
                            Toast.makeText(ManageStudentsActivity.this, "Student deleted!", Toast.LENGTH_SHORT).show();
                        }
                    });
                loadStudentsFromFirebase();
            })
            .addOnFailureListener(e -> {
                Toast.makeText(ManageStudentsActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
    }
}
