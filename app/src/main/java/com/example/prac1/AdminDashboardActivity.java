package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalStudents, tvTotalVotes;
    private Button btnManageStudents, btnManageCandidates, btnManageElections, btnAdminResults, btnPublishResults, btnLogout;
    private FirebaseFirestore db;
    private com.example.prac1.model.Election activeElection;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        db = FirebaseFirestore.getInstance();
        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalVotes = findViewById(R.id.tvTotalVotes);
        
        btnManageStudents = findViewById(R.id.btnManageStudents);
        btnManageCandidates = findViewById(R.id.btnManageCandidates);
        btnManageElections = findViewById(R.id.btnManageElections);
        btnAdminResults = findViewById(R.id.btnAdminResults);
        btnPublishResults = findViewById(R.id.btnPublishResults);
        btnLogout = findViewById(R.id.btnAdminLogout);

        // Fresh stats on open
        updateStats(null);
        loadActiveElection();

        btnManageStudents.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageStudentsActivity.class);
            startActivity(intent);
        });

        btnManageCandidates.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageCandidatesActivity.class);
            startActivity(intent);
        });

        btnManageElections.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ManageElectionsActivity.class);
            startActivity(intent);
        });



        btnAdminResults.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, ResultsActivity.class);
            if (activeElection != null) {
                intent.putExtra("ELECTION_ID", activeElection.getId());
                intent.putExtra("IS_ADMIN", true); // Pass admin flag to bypass publish check
            }
            startActivity(intent);
        });

        btnPublishResults.setOnClickListener(v -> {
            if (activeElection != null) {
                boolean newStatus = !activeElection.isResultsPublished();
                btnPublishResults.setEnabled(false); // Disable to prevent multiple clicks
                
                db.collection("elections").document(activeElection.getId())
                        .update("resultsPublished", newStatus)
                        .addOnSuccessListener(aVoid -> {
                            activeElection.setResultsPublished(newStatus);
                            btnPublishResults.setEnabled(true);
                            btnPublishResults.setText(newStatus ? "UNPUBLISH RESULTS" : "PUBLISH RESULTS");
                            Toast.makeText(this, newStatus ? "Results Published!" : "Results Hidden!", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            btnPublishResults.setEnabled(true);
                            Toast.makeText(this, "Failed to update: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else {
                Toast.makeText(this, "No active election to publish", Toast.LENGTH_SHORT).show();
            }
        });

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(AdminDashboardActivity.this, RoleSelectionActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Just load election, it will update stats automatically
        loadActiveElection();
    }

    private void loadActiveElection() {
        btnPublishResults.setText("LOADING...");
        btnPublishResults.setEnabled(false);

        // Fetch directly since Firestore rules seem to be open
        fetchElectionData();
    }

    private void fetchElectionData() {
        db.collection("elections").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                if (task.getResult() != null && !task.getResult().isEmpty()) {
                    // Find an active one, or just take the first one available
                    QueryDocumentSnapshot doc = null;
                    for (QueryDocumentSnapshot d : task.getResult()) {
                        if (Boolean.TRUE.equals(d.getBoolean("active"))) {
                            doc = d;
                            break;
                        }
                    }
                    if (doc == null) doc = (QueryDocumentSnapshot) task.getResult().getDocuments().get(0);

                    activeElection = doc.toObject(com.example.prac1.model.Election.class);
                    activeElection.setId(doc.getId());
                    btnPublishResults.setText(activeElection.isResultsPublished() ? "UNPUBLISH RESULTS" : "PUBLISH RESULTS");
                    btnPublishResults.setEnabled(true);

                    // Update stats specifically for THIS election
                    updateStats(activeElection.getId());
                } else {
                    btnPublishResults.setText("NO ELECTION FOUND");
                    btnPublishResults.setEnabled(false);
                    updateStats(null);
                }
            } else {
                btnPublishResults.setText("LOAD ERROR");
                btnPublishResults.setEnabled(false);
                Toast.makeText(this, "Error loading election: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStats(String electionId) {
        // Fetch Total Registered Students (This remains global)
        db.collection("students").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                tvTotalStudents.setText(String.valueOf(task.getResult().size()));
            } else {
                tvTotalStudents.setText("ERR");
            }
        });

        // Fetch Total Votes for THIS specific election
        if (electionId != null) {
            db.collection("votes")
                    .whereEqualTo("electionId", electionId)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            tvTotalVotes.setText(String.valueOf(task.getResult().size()));
                        } else {
                            tvTotalVotes.setText("ERR");
                        }
                    });
        } else {
            tvTotalVotes.setText("0");
        }
    }
}
