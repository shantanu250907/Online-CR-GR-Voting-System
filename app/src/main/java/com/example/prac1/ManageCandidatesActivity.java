package com.example.prac1;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prac1.adapter.CandidateAdapter;
import com.example.prac1.model.Candidate;
import com.example.prac1.model.Election;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageCandidatesActivity extends AppCompatActivity {

    private RecyclerView rvCandidates;
    private CandidateAdapter adapter;
    private FloatingActionButton fabAddCandidate;
    private List<Candidate> candidateList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_candidates);

        db = FirebaseFirestore.getInstance();
        rvCandidates = findViewById(R.id.rvCandidates);
        fabAddCandidate = findViewById(R.id.fabAddCandidate);

        rvCandidates.setLayoutManager(new LinearLayoutManager(this));
        
        candidateList = new ArrayList<>();
        adapter = new CandidateAdapter(candidateList, candidate -> {
            showEditCandidateDialog(candidate);
        });
        rvCandidates.setAdapter(adapter);

        loadCandidatesFromFirebase();

        fabAddCandidate.setOnClickListener(v -> {
            showAddCandidateDialog();
        });
    }

    private void loadCandidatesFromFirebase() {
        db.collection("candidates").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                candidateList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Candidate c = document.toObject(Candidate.class);
                    c.setId(document.getId());
                    candidateList.add(c);
                }
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Error getting candidates: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddCandidateDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Add Candidate");

        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        scrollView.addView(layout);

        final android.widget.EditText inputName = new android.widget.EditText(this);
        inputName.setHint("Candidate Name");
        layout.addView(inputName);

        final android.widget.EditText inputRoll = new android.widget.EditText(this);
        inputRoll.setHint("Roll Number");
        layout.addView(inputRoll);

        final android.widget.EditText inputAbout = new android.widget.EditText(this);
        inputAbout.setHint("About Candidate");
        layout.addView(inputAbout);

        final android.widget.EditText inputManifesto = new android.widget.EditText(this);
        inputManifesto.setHint("Manifesto");
        layout.addView(inputManifesto);

        final android.widget.Spinner spinnerElection = new android.widget.Spinner(this);
        List<String> electionTitles = new ArrayList<>();
        List<String> electionIds = new ArrayList<>();

        db.collection("elections").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Election e = document.toObject(Election.class);
                    electionTitles.add(e.getTitle());
                    electionIds.add(document.getId());
                }
                android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, electionTitles);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerElection.setAdapter(spinnerAdapter);
            }
        });

        layout.addView(new android.widget.TextView(this) {{ setText("Assign to Election:"); setPadding(0, 20, 0, 0); }});
        layout.addView(spinnerElection);

        builder.setView(scrollView);
        builder.setPositiveButton("Add", (dialog, which) -> {
            String name = inputName.getText().toString();
            String roll = inputRoll.getText().toString();
            String electionId = electionIds.isEmpty() ? "" : electionIds.get(spinnerElection.getSelectedItemPosition());

            Candidate c = new Candidate();
            c.setName(name);
            c.setStudentId(roll);
            c.setAbout(inputAbout.getText().toString());
            c.setManifesto(inputManifesto.getText().toString());
            c.setElectionId(electionId);
            c.setDepartment("Data Science");
            c.setDivision("B");

            db.collection("candidates").add(c).addOnSuccessListener(documentReference -> {
                loadCandidatesFromFirebase();
                Toast.makeText(this, "Candidate added to Firebase!", Toast.LENGTH_SHORT).show();
            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Error adding candidate", Toast.LENGTH_SHORT).show();
            });
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void showEditCandidateDialog(Candidate candidate) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Edit Candidate");

        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 20);
        scrollView.addView(layout);

        final android.widget.EditText inputName = new android.widget.EditText(this);
        inputName.setHint("Candidate Name");
        inputName.setText(candidate.getName());
        layout.addView(inputName);

        final android.widget.EditText inputAbout = new android.widget.EditText(this);
        inputAbout.setHint("About Candidate");
        inputAbout.setText(candidate.getAbout());
        layout.addView(inputAbout);

        // Add Election Spinner to Edit Dialog
        final android.widget.Spinner spinnerElection = new android.widget.Spinner(this);
        List<String> electionTitles = new ArrayList<>();
        List<String> electionIds = new ArrayList<>();

        db.collection("elections").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                int currentSelection = 0;
                for (int i = 0; i < task.getResult().size(); i++) {
                    QueryDocumentSnapshot doc = (QueryDocumentSnapshot) task.getResult().getDocuments().get(i);
                    Election e = doc.toObject(Election.class);
                    electionTitles.add(e.getTitle());
                    electionIds.add(doc.getId());
                    if (doc.getId().equals(candidate.getElectionId())) {
                        currentSelection = i;
                    }
                }
                android.widget.ArrayAdapter<String> spinnerAdapter = new android.widget.ArrayAdapter<>(this, android.R.layout.simple_spinner_item, electionTitles);
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerElection.setAdapter(spinnerAdapter);
                spinnerElection.setSelection(currentSelection);
            }
        });

        layout.addView(new android.widget.TextView(this) {{ setText("Change Election:"); setPadding(0, 20, 0, 0); }});
        layout.addView(spinnerElection);

        builder.setView(scrollView);
        builder.setPositiveButton("Update", (dialog, which) -> {
            candidate.setName(inputName.getText().toString());
            candidate.setAbout(inputAbout.getText().toString());
            if (!electionIds.isEmpty()) {
                candidate.setElectionId(electionIds.get(spinnerElection.getSelectedItemPosition()));
            }
            
            db.collection("candidates").document(candidate.getId()).set(candidate)
                .addOnSuccessListener(aVoid -> {
                    loadCandidatesFromFirebase();
                    Toast.makeText(this, "Candidate updated!", Toast.LENGTH_SHORT).show();
                });
        });

        builder.setNeutralButton("Delete", (dialog, which) -> {
            String cId = candidate.getId();
            db.collection("candidates").document(cId).delete()
                .addOnSuccessListener(aVoid -> {
                    // Delete all votes associated with this deleted candidate
                    db.collection("votes").whereEqualTo("candidateId", cId).get()
                        .addOnSuccessListener(queryDocumentSnapshots -> {
                            com.google.firebase.firestore.WriteBatch batch = db.batch();
                            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                                batch.delete(doc.getReference());
                            }
                            batch.commit();
                        });
                    
                    loadCandidatesFromFirebase();
                    Toast.makeText(this, "Candidate and their votes deleted!", Toast.LENGTH_SHORT).show();
                });
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }
}
