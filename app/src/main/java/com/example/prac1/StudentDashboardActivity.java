package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.prac1.model.Student;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class StudentDashboardActivity extends AppCompatActivity {

    private TextView tvWelcomeName, tvStudentId, tvDept, tvDiv, tvElectionTitleText, tvElectionDesc;
    private Chip tvElectionStatus, tvVotingStatus;
    private Button btnVoteNow, btnLogout;
    private View btnCandidates, btnResults, cardElection;
    private com.example.prac1.model.Election activeElection = null;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        db = FirebaseFirestore.getInstance();

        // Initialize Views
        tvWelcomeName = findViewById(R.id.tvWelcomeName);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvDept = findViewById(R.id.tvDept);
        tvDiv = findViewById(R.id.tvDiv);
        tvElectionTitleText = findViewById(R.id.tvElectionTitle);
        tvElectionDesc = findViewById(R.id.tvElectionDescription);

        tvElectionStatus = findViewById(R.id.tvElectionStatus);
        tvVotingStatus = findViewById(R.id.tvVotingStatus);

        btnVoteNow = findViewById(R.id.btnVoteNow);
        btnCandidates = findViewById(R.id.btnCandidates);
        btnResults = findViewById(R.id.btnResults);
        btnLogout = findViewById(R.id.btnLogout);
        cardElection = findViewById(R.id.cardElection);

        // Get data from intent or SharedPreferences
        String studentId = getIntent().getStringExtra("STUDENT_ID");
        if (studentId == null) {
            studentId = getSharedPreferences("PREFS", MODE_PRIVATE).getString("STUDENT_ID", "");
        }
        
        loadStudentData(studentId);

        // Click Listeners
        btnVoteNow.setOnClickListener(v -> {
            String status = tvVotingStatus.getText().toString();
            if (status.equals("VOTED")) {
                Toast.makeText(this, "You have already voted.", Toast.LENGTH_LONG).show();
            } else if (activeElection == null) {
                Toast.makeText(this, "No active election at the moment.", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(StudentDashboardActivity.this, CandidateListActivity.class);
                intent.putExtra("ELECTION_ID", activeElection.getElectionId());
                intent.putExtra("ELECTION_TITLE", activeElection.getTitle());
                startActivity(intent);
            }
        });

        btnCandidates.setOnClickListener(v -> {
            if (activeElection != null) {
                Intent intent = new Intent(this, CandidateListActivity.class);
                intent.putExtra("ELECTION_ID", activeElection.getElectionId());
                intent.putExtra("ELECTION_TITLE", activeElection.getTitle());
                startActivity(intent);
            } else {
                Toast.makeText(this, "No active election.", Toast.LENGTH_SHORT).show();
            }
        });

        btnResults.setOnClickListener(v -> {
            if (activeElection != null) {
                if (activeElection.isResultsPublished()) {
                    Intent intent = new Intent(this, ResultsActivity.class);
                    intent.putExtra("ELECTION_ID", activeElection.getElectionId());
                    startActivity(intent);
                } else {
                    Toast.makeText(this, "Results have not been published yet.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No active election.", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(StudentDashboardActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadActiveElection();
    }

    private void updateUI() {
        if (activeElection == null) {
            updateStatusChips(false);
            return;
        }

        // Show loading state immediately while fetching vote status
        btnVoteNow.setEnabled(false);
        btnVoteNow.setText("Checking status...");

        String currentId = getSharedPreferences("PREFS", MODE_PRIVATE).getString("STUDENT_ID", "");
        if (!currentId.isEmpty()) {
            db.collection("votes")
                    .whereEqualTo("studentId", currentId)
                    .whereEqualTo("electionId", activeElection.getElectionId())
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {
                            com.google.firebase.firestore.DocumentSnapshot voteDoc = task.getResult().getDocuments().get(0);
                            String cId = voteDoc.getString("candidateId");
                            
                            // Check if the candidate they voted for still exists
                            if (cId != null) {
                                db.collection("candidates").document(cId).get().addOnCompleteListener(cTask -> {
                                    if (cTask.isSuccessful() && cTask.getResult() != null && cTask.getResult().exists()) {
                                        updateStatusChips(true);
                                    } else {
                                        // Candidate was deleted! Remove this invalid vote and let student vote again
                                        db.collection("votes").document(voteDoc.getId()).delete();
                                        updateStatusChips(false);
                                    }
                                });
                            } else {
                                updateStatusChips(true);
                            }
                        } else {
                            updateStatusChips(false);
                        }
                    });
        }
    }

    private void updateStatusChips(boolean hasVoted) {
        boolean resultsPublished = activeElection != null && activeElection.isResultsPublished();

        // Update Election Status Chip
        if (activeElection == null) {
            tvElectionStatus.setText("NO ELECTION");
            tvElectionStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
            tvElectionStatus.setTextColor(android.graphics.Color.WHITE);
            cardElection.setAlpha(0.6f);
            tvElectionTitleText.setText("No Election Currently Available");
            tvElectionDesc.setVisibility(View.GONE);
        } else if (resultsPublished) {
            tvElectionStatus.setText("COMPLETED");
            tvElectionStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
            tvElectionStatus.setTextColor(android.graphics.Color.WHITE);
            cardElection.setAlpha(1.0f);
        } else {
            tvElectionStatus.setText("ACTIVE");
            tvElectionStatus.setChipBackgroundColorResource(android.R.color.holo_green_light);
            tvElectionStatus.setTextColor(android.graphics.Color.parseColor("#2E7D32"));
            cardElection.setAlpha(1.0f);
        }
        
        // Update Voting Status Chip and Button
        if (activeElection == null) {
            tvVotingStatus.setText("N/A");
            tvVotingStatus.setChipBackgroundColorResource(android.R.color.darker_gray);
            btnVoteNow.setEnabled(false);
            btnVoteNow.setText("COMING SOON");
        } else if (hasVoted) {
            tvVotingStatus.setText("VOTED");
            tvVotingStatus.setChipBackgroundColorResource(android.R.color.holo_blue_light);
            tvVotingStatus.setTextColor(android.graphics.Color.WHITE);
            btnVoteNow.setEnabled(false);
            btnVoteNow.setAlpha(0.5f);
            btnVoteNow.setText("VOTE SUBMITTED");
        } else if (resultsPublished) {
            tvVotingStatus.setText("CLOSED");
            tvVotingStatus.setChipBackgroundColorResource(android.R.color.holo_red_light);
            tvVotingStatus.setTextColor(android.graphics.Color.WHITE);
            btnVoteNow.setEnabled(false);
            btnVoteNow.setAlpha(0.5f);
            btnVoteNow.setText("VOTING ENDED");
        } else {
            tvVotingStatus.setText("NOT VOTED");
            tvVotingStatus.setChipBackgroundColorResource(android.R.color.holo_orange_light);
            btnVoteNow.setEnabled(true);
            btnVoteNow.setAlpha(1.0f);
            btnVoteNow.setText(getString(R.string.choose_candidate));
        }

        // Visual feedback for Results card
        View cardResults = findViewById(R.id.cardResults);
        if (cardResults != null) {
            cardResults.setAlpha(resultsPublished ? 1.0f : 0.5f);
        }
    }

    private void loadStudentData(String studentId) {
        db.collection("students")
                .whereEqualTo("studentId", studentId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Student s = document.toObject(Student.class);
                            tvStudentId.setText("ID: " + s.getStudentId());
                            tvWelcomeName.setText("Welcome, " + s.getName());
                            tvDept.setText(s.getDepartment());
                            tvDiv.setText(s.getDivision());
                            break;
                        }
                    }
                });
    }

    private void loadActiveElection() {
        // Reset state before loading new data to avoid flashing old status
        activeElection = null;
        btnVoteNow.setEnabled(false);
        btnVoteNow.setText("Loading Election...");

        // Filter to only get elections where "active" is true
        db.collection("elections")
                .whereEqualTo("active", true)
                .limit(1)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && !task.getResult().isEmpty()) {
                        activeElection = task.getResult().getDocuments().get(0).toObject(com.example.prac1.model.Election.class);
                        activeElection.setElectionId(task.getResult().getDocuments().get(0).getId());
                        tvElectionTitleText.setText(activeElection.getTitle());
                        tvElectionDesc.setText(activeElection.getDescription());
                        tvElectionDesc.setVisibility(View.VISIBLE);
                        cardElection.setVisibility(View.VISIBLE);
                        updateUI();
                    } else {
                        activeElection = null;
                        tvElectionTitleText.setText("No Active Election");
                        tvElectionDesc.setVisibility(View.GONE);
                        cardElection.setVisibility(View.VISIBLE); // Keep card but show "No Active" status
                        updateStatusChips(false);
                    }
                });
    }
}
