package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

public class CandidateProfileActivity extends AppCompatActivity {

    private TextView tvName, tvRoll, tvDeptDiv, tvAbout, tvManifesto;
    private Button btnSelect;
    private ImageView ivProfile;
    private String candidateId, candidateName, electionTitle;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_profile);

        db = FirebaseFirestore.getInstance();

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Candidate Profile");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        tvName = findViewById(R.id.tvProfileName);
        tvRoll = findViewById(R.id.tvProfileRoll);
        tvDeptDiv = findViewById(R.id.tvProfileDeptDiv);
        tvAbout = findViewById(R.id.tvProfileAbout);
        tvManifesto = findViewById(R.id.tvProfileManifesto);
        btnSelect = findViewById(R.id.btnSelectCandidate);
        ivProfile = findViewById(R.id.ivProfileLarge);

        // Get data from Intent
        candidateId = getIntent().getStringExtra("CANDIDATE_ID");
        candidateName = getIntent().getStringExtra("CANDIDATE_NAME");
        String roll = getIntent().getStringExtra("CANDIDATE_ROLL");
        String dept = getIntent().getStringExtra("CANDIDATE_DEPT");
        String div = getIntent().getStringExtra("CANDIDATE_DIV");
        String about = getIntent().getStringExtra("CANDIDATE_ABOUT");
        String manifesto = getIntent().getStringExtra("CANDIDATE_MANIFESTO");
        String electionId = getIntent().getStringExtra("ELECTION_ID");
        electionTitle = getIntent().getStringExtra("ELECTION_TITLE");

        // Get current student vote status from backend
        android.content.SharedPreferences session = getSharedPreferences("PREFS", MODE_PRIVATE);
        String currentStudentId = session.getString("STUDENT_ID", "");
        
        btnSelect.setVisibility(android.view.View.GONE); // Default hidden

        if (!currentStudentId.isEmpty() && electionId != null) {
            db.collection("votes")
                    .whereEqualTo("studentId", currentStudentId)
                    .whereEqualTo("electionId", electionId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (task.getResult().isEmpty()) {
                                btnSelect.setVisibility(android.view.View.VISIBLE);
                            }
                        } else {
                            Toast.makeText(CandidateProfileActivity.this, "Error checking vote status", Toast.LENGTH_SHORT).show();
                        }
                    });
        }

        tvName.setText(candidateName != null ? candidateName : "");
        tvRoll.setText("Roll No: " + (roll != null ? roll : ""));
        tvDeptDiv.setText((dept != null ? dept : "") + " - Division " + (div != null ? div : ""));
        tvAbout.setText(about);
        tvManifesto.setText(manifesto);

        btnSelect.setOnClickListener(v -> {
            Intent intent = new Intent(CandidateProfileActivity.this, VoteConfirmationActivity.class);
            intent.putExtra("CANDIDATE_ID", candidateId);
            intent.putExtra("CANDIDATE_NAME", candidateName);
            intent.putExtra("ELECTION_ID", electionId);
            intent.putExtra("ELECTION_TITLE", electionTitle);
            startActivity(intent);
        });
    }
}
