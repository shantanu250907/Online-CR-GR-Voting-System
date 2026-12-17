package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;

import com.example.prac1.model.Student;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class StudentLoginActivity extends AppCompatActivity {

    private TextInputEditText etStudentId, etPassword;
    private Button btnLogin;
    private ProgressBar progressBar;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_login);

        db = FirebaseFirestore.getInstance();

        etStudentId = findViewById(R.id.etStudentId);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);
        
        btnLogin.setOnClickListener(v -> {
            String studentId = etStudentId.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (studentId.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            loginStudent(studentId, password);
        });
    }

    private void loginStudent(String studentId, String password) {
        progressBar.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        String upperId = studentId.toUpperCase().trim();

        // Attempt Anonymous Sign-in but don't block if it fails
        FirebaseAuth.getInstance().signInAnonymously().addOnCompleteListener(authTask -> {
            // Even if auth fails, we try to fetch student data (in case rules are public)
            db.collection("students").document(upperId).get()
                .addOnCompleteListener(task -> {
                    progressBar.setVisibility(View.GONE);
                    btnLogin.setEnabled(true);

                    if (task.isSuccessful() && task.getResult().exists()) {
                        Student student = task.getResult().toObject(Student.class);
                        if (student != null && student.getPassword().equals(password)) {
                            if (!student.isEligible()) {
                                Toast.makeText(this, "You are not eligible to vote!", Toast.LENGTH_LONG).show();
                                return;
                            }

                            // Save session
                            getSharedPreferences("PREFS", MODE_PRIVATE).edit()
                                    .putString("STUDENT_ID", student.getStudentId())
                                    .apply();
                            
                            Toast.makeText(StudentLoginActivity.this, "Welcome " + student.getName(), Toast.LENGTH_SHORT).show();
                            
                            Intent intent = new Intent(StudentLoginActivity.this, StudentDashboardActivity.class);
                            intent.putExtra("STUDENT_ID", student.getStudentId());
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "Invalid Password!", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        // If both auth failed and data fetch failed, then show error
                        if (!task.isSuccessful()) {
                            Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Student not found!", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
        });
    }
}
