package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class StudentAuthChoiceActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_auth_choice);

        Button btnLogin = findViewById(R.id.btnGoToLogin);
        Button btnRegister = findViewById(R.id.btnGoToRegister);
        TextView tvBack = findViewById(R.id.tvBackToRoles);

        btnLogin.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentLoginActivity.class));
        });

        btnRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, StudentRegisterActivity.class));
        });

        tvBack.setOnClickListener(v -> finish());
    }
}
