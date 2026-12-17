package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class VoteSuccessActivity extends AppCompatActivity {

    private TextView tvElection;
    private Button btnBackToDashboard;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vote_success);

        tvElection = findViewById(R.id.tvSuccessElection);
        btnBackToDashboard = findViewById(R.id.btnBackToDashboard);

        String electionTitle = getIntent().getStringExtra("ELECTION_TITLE");
        tvElection.setText(electionTitle);

        btnBackToDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(VoteSuccessActivity.this, StudentDashboardActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            // In a real app, you'd pass the student ID back or retrieve from session
            startActivity(intent);
            finish();
        });
    }
}
