package com.example.prac1;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.adapter.CandidateAdapter;
import com.example.prac1.model.Candidate;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CandidateListActivity extends AppCompatActivity implements CandidateAdapter.OnCandidateClickListener {

    private RecyclerView rvCandidates;
    private CandidateAdapter adapter;
    private List<Candidate> candidateList;
    private String electionTitle;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_candidate_list);

        db = FirebaseFirestore.getInstance();
        electionTitle = getIntent().getStringExtra("ELECTION_TITLE");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        rvCandidates = findViewById(R.id.rvCandidates);
        rvCandidates.setLayoutManager(new LinearLayoutManager(this));

        loadCandidates();
    }

    private void loadCandidates() {
        String targetElectionId = getIntent().getStringExtra("ELECTION_ID");
        if (targetElectionId == null) return;

        db.collection("candidates")
                .whereEqualTo("electionId", targetElectionId)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        candidateList = new ArrayList<>();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Candidate candidate = document.toObject(Candidate.class);
                            candidate.setId(document.getId());
                            candidateList.add(candidate);
                        }
                        adapter = new CandidateAdapter(candidateList, CandidateListActivity.this);
                        rvCandidates.setAdapter(adapter);
                    } else {
                        android.widget.Toast.makeText(CandidateListActivity.this, "Failed to load candidates", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onProfileClick(Candidate candidate) {
        Intent intent = new Intent(this, CandidateProfileActivity.class);
        // Pass candidate details
        intent.putExtra("CANDIDATE_ID", candidate.getCandidateId());
        intent.putExtra("CANDIDATE_NAME", candidate.getName());
        intent.putExtra("CANDIDATE_ROLL", candidate.getStudentId());
        intent.putExtra("CANDIDATE_DEPT", candidate.getDepartment());
        intent.putExtra("CANDIDATE_DIV", candidate.getDivision());
        intent.putExtra("CANDIDATE_ABOUT", candidate.getAbout());
        intent.putExtra("CANDIDATE_MANIFESTO", candidate.getManifesto());
        intent.putExtra("ELECTION_ID", candidate.getElectionId());
        intent.putExtra("ELECTION_TITLE", electionTitle);
        startActivity(intent);
    }

    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
