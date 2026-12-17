package com.example.prac1;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.adapter.ResultsAdapter;
import com.example.prac1.model.Candidate;
import com.example.prac1.model.CandidateResult;
import com.example.prac1.model.Election;
import com.example.prac1.model.Vote;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultsActivity extends AppCompatActivity {

    private TextView tvWinnerName, tvWinnerVotes;
    private RecyclerView rvResultsList;
    private ResultsAdapter adapter;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        db = FirebaseFirestore.getInstance();

        tvWinnerName = findViewById(R.id.tvWinnerName);
        tvWinnerVotes = findViewById(R.id.tvWinnerVotes);
        rvResultsList = findViewById(R.id.rvResultsList);
        rvResultsList.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(this));

        loadRealResults();
    }

    private void loadRealResults() {
        String targetElectionId = getIntent().getStringExtra("ELECTION_ID");
        
        if (targetElectionId == null) {
            db.collection("elections").limit(1).get().addOnCompleteListener(task -> {
                if (task.isSuccessful() && !task.getResult().isEmpty()) {
                    fetchResults(task.getResult().getDocuments().get(0).getId());
                }
            });
        } else {
            fetchResults(targetElectionId);
        }
    }

    private void fetchResults(String electionId) {
        boolean isAdmin = getIntent().getBooleanExtra("IS_ADMIN", false);
        
        db.collection("elections").document(electionId).get().addOnCompleteListener(electionTask -> {
            if (electionTask.isSuccessful() && electionTask.getResult().exists()) {
                String electionTitle = electionTask.getResult().getString("title");
                if (getSupportActionBar() != null && electionTitle != null) {
                    getSupportActionBar().setTitle(electionTitle + " Results");
                }

                Boolean isPublished = electionTask.getResult().getBoolean("resultsPublished");
                
                // Allow if results are published OR if the requester is an admin
                if ((isPublished != null && isPublished) || isAdmin) {
                    db.collection("candidates")
                            .whereEqualTo("electionId", electionId)
                            .get()
                            .addOnCompleteListener(candidateTask -> {
                                if (candidateTask.isSuccessful()) {
                                    if (candidateTask.getResult().isEmpty()) {
                                        tvWinnerName.setText("No Candidates");
                                        Toast.makeText(this, "No candidates found for this election.", Toast.LENGTH_SHORT).show();
                                        return;
                                    }
                                    
                                    List<Candidate> candidates = new ArrayList<>();
                                    for (QueryDocumentSnapshot doc : candidateTask.getResult()) {
                                        Candidate c = doc.toObject(Candidate.class);
                                        c.setId(doc.getId());
                                        candidates.add(c);
                                    }

                                    db.collection("votes")
                                            .whereEqualTo("electionId", electionId)
                                            .get()
                                            .addOnCompleteListener(voteTask -> {
                                                if (voteTask.isSuccessful()) {
                                                    Map<String, Integer> voteCounts = new HashMap<>();
                                                    int totalVotes = 0;
                                                    for (QueryDocumentSnapshot voteDoc : voteTask.getResult()) {
                                                        String cId = voteDoc.getString("candidateId");
                                                        if (cId != null) {
                                                            voteCounts.put(cId, voteCounts.getOrDefault(cId, 0) + 1);
                                                            totalVotes++;
                                                        }
                                                    }

                                                    List<CandidateResult> results = new ArrayList<>();
                                                    CandidateResult winner = null;
                                                    int maxVotes = -1;

                                                    for (Candidate c : candidates) {
                                                        int count = voteCounts.getOrDefault(c.getId(), 0);
                                                        int percentage = totalVotes > 0 ? (count * 100 / totalVotes) : 0;
                                                        CandidateResult cr = new CandidateResult(c.getName(), count, percentage);
                                                        results.add(cr);

                                                        if (count > maxVotes) {
                                                            maxVotes = count;
                                                            winner = cr;
                                                        }
                                                    }

                                                    adapter = new ResultsAdapter(results);
                                                    rvResultsList.setAdapter(adapter);

                                                    if (winner != null && totalVotes > 0) {
                                                        tvWinnerName.setText(winner.getCandidateName());
                                                        tvWinnerVotes.setText(winner.getVoteCount() + " Votes");
                                                    } else {
                                                        tvWinnerName.setText("No Votes Yet");
                                                        tvWinnerVotes.setText("0 Votes recorded");
                                                    }
                                                }
                                            });
                                }
                            });
                } else {
                    Toast.makeText(this, "Results for this election are not published yet.", Toast.LENGTH_LONG).show();
                    finish();
                }
            } else {
                Toast.makeText(this, "Election not found.", Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }
}
