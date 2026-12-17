package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.prac1.model.Student;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentRegisterActivity extends AppCompatActivity {

    private TextInputEditText etName, etId, etPrn, etDiv, etPassword;
    private Button btnRegister;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_register);

        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etRegName);
        etId = findViewById(R.id.etRegStudentId);
        etPrn = findViewById(R.id.etRegPrn);
        etDiv = findViewById(R.id.etRegDiv);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        TextView tvBackToLogin = findViewById(R.id.tvBackToLogin);

        btnRegister.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String id = etId.getText().toString().trim();
            String div = etDiv.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (name.isEmpty() || id.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
                return;
            }

            String upperId = id.toUpperCase().trim();
            if (!upperId.startsWith("DS")) {
                Toast.makeText(this, "Roll No must start with 'DS'", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                String numericPart = upperId.substring(2);
                int rollNum = Integer.parseInt(numericPart);
                if (rollNum < 65 || rollNum > 129) {
                    Toast.makeText(this, "Registration allowed only for Roll No DS065 to DS129", Toast.LENGTH_LONG).show();
                    return;
                }
            } catch (Exception e) {
                Toast.makeText(this, "Invalid Roll Number. Example: DS065", Toast.LENGTH_SHORT).show();
                return;
            }

            checkAndRegister(new Student(upperId, name, password, "Data Science", div, true));
        });

        tvBackToLogin.setOnClickListener(v -> finish());
    }

    private void checkAndRegister(Student student) {
        btnRegister.setEnabled(false);
        
        // First check if student already exists
        db.collection("students").document(student.getStudentId()).get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful() && task.getResult().exists()) {
                    btnRegister.setEnabled(true);
                    Toast.makeText(this, "Student already registered!", Toast.LENGTH_SHORT).show();
                } else {
                    // Register new student
                    db.collection("students").document(student.getStudentId()).set(student)
                        .addOnSuccessListener(aVoid -> {
                            btnRegister.setEnabled(true);
                            Toast.makeText(this, "Registration Successful!", Toast.LENGTH_LONG).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            btnRegister.setEnabled(true);
                            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
                }
            });
    }
}
