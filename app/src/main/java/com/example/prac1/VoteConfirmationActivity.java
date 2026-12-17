package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.Executor;

public class VoteConfirmationActivity extends AppCompatActivity {

    private TextView tvCandidateName;
    private Button btnConfirm, btnGoBack;
    private String candidateId, candidateName, electionId, electionTitle;
    private FirebaseFirestore db;

    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vote_confirmation);

        db = FirebaseFirestore.getInstance();

        tvCandidateName = findViewById(R.id.tvConfirmCandidateName);
        btnConfirm = findViewById(R.id.btnConfirmVote);
        btnGoBack = findViewById(R.id.btnGoBack);

        candidateId = getIntent().getStringExtra("CANDIDATE_ID");
        candidateName = getIntent().getStringExtra("CANDIDATE_NAME");
        electionId = getIntent().getStringExtra("ELECTION_ID");
        electionTitle = getIntent().getStringExtra("ELECTION_TITLE");

        tvCandidateName.setText(candidateName);

        // Setup Biometric
        setupBiometric();

        btnConfirm.setOnClickListener(v -> {
            // Show fingerprint prompt instead of direct submission
            biometricPrompt.authenticate(promptInfo);
        });

        btnGoBack.setOnClickListener(v -> finish());
    }

    private void setupBiometric() {
        executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(VoteConfirmationActivity.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode, @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(getApplicationContext(), "Authentication error: " + errString, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onAuthenticationSucceeded(@NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                // If fingerprint matches, then submit the vote
                submitMockVote();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Authentication failed!", Toast.LENGTH_SHORT).show();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Biometric Authentication")
                .setSubtitle("Please scan your fingerprint to confirm your vote")
                .setNegativeButtonText("Use Password")
                .build();
    }

    private void submitMockVote() {
        android.content.SharedPreferences sessionPrefs = getSharedPreferences("PREFS", MODE_PRIVATE);
        String currentStudentId = sessionPrefs.getString("STUDENT_ID", "UNKNOWN");

        com.example.prac1.model.Vote vote = new com.example.prac1.model.Vote(currentStudentId, candidateId, electionId);

        db.collection("votes").add(vote).addOnSuccessListener(documentReference -> {
            Toast.makeText(VoteConfirmationActivity.this, "Vote Cast Successfully!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(VoteConfirmationActivity.this, VoteSuccessActivity.class);
            intent.putExtra("ELECTION_TITLE", electionTitle != null ? electionTitle : (electionId != null ? electionId : "Election"));
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        }).addOnFailureListener(e -> {
            Toast.makeText(VoteConfirmationActivity.this, "Failed to cast vote: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }
}
