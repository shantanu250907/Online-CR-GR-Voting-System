package com.example.prac1;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.prac1.adapter.ElectionAdapter;
import com.example.prac1.model.Election;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageElectionsActivity extends AppCompatActivity implements ElectionAdapter.OnElectionInteractionListener {

    private RecyclerView rvElections;
    private ElectionAdapter adapter;
    private FloatingActionButton fabAddElection;
    private List<Election> electionList;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_elections);

        db = FirebaseFirestore.getInstance();
        rvElections = findViewById(R.id.rvElections);
        fabAddElection = findViewById(R.id.fabAddElection);

        rvElections.setLayoutManager(new LinearLayoutManager(this));
        
        electionList = new ArrayList<>();
        adapter = new ElectionAdapter(electionList, this);
        rvElections.setAdapter(adapter);

        loadElectionsFromFirebase();

        fabAddElection.setOnClickListener(v -> showAddElectionDialog());
    }

    private void loadElectionsFromFirebase() {
        db.collection("elections").get().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                electionList.clear();
                for (QueryDocumentSnapshot document : task.getResult()) {
                    Election e = document.toObject(Election.class);
                    e.setId(document.getId());
                    electionList.add(e);
                }
                adapter.notifyDataSetChanged();
            } else {
                Toast.makeText(this, "Error: " + task.getException(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showAddElectionDialog() {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(this);
        builder.setTitle("Create New Election");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 40, 50, 10);

        final android.widget.EditText inputTitle = new android.widget.EditText(this);
        inputTitle.setHint("Election Title");
        layout.addView(inputTitle);

        final android.widget.EditText inputDesc = new android.widget.EditText(this);
        inputDesc.setHint("Description");
        layout.addView(inputDesc);

        builder.setView(layout);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String title = inputTitle.getText().toString().trim();
            String desc = inputDesc.getText().toString().trim();

            if (!title.isEmpty()) {
                Election newElection = new Election(title, desc, System.currentTimeMillis(), System.currentTimeMillis() + 86400000L, false);
                db.collection("elections").add(newElection).addOnSuccessListener(documentReference -> {
                    loadElectionsFromFirebase();
                    Toast.makeText(this, "Election created!", Toast.LENGTH_SHORT).show();
                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Error creating election", Toast.LENGTH_SHORT).show();
                });
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onStatusToggle(Election election) {
        boolean newStatus = !election.isActive();

        if (newStatus) {
            // अगर हम इलेक्शन को Active कर रहे हैं, तो पहले बाकी सबको Inactive करना होगा
            db.collection("elections")
                .whereEqualTo("active", true)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    com.google.firebase.firestore.WriteBatch batch = db.batch();
                    
                    // पुराने सभी एक्टिव इलेक्शंस को इनएक्टिव करें
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        batch.update(doc.getReference(), "active", false);
                    }
                    
                    // इस नए इलेक्शन को एक्टिव करें और इसके रिजल्ट्स को अन-पब्लिश करें ताकि वोटिंग शुरू हो सके
                    batch.update(db.collection("elections").document(election.getId()), "active", true);
                    batch.update(db.collection("elections").document(election.getId()), "resultsPublished", false);
                    
                    batch.commit().addOnSuccessListener(aVoid -> {
                        Toast.makeText(this, "Election activated and others deactivated", Toast.LENGTH_SHORT).show();
                        loadElectionsFromFirebase(); // UI रिफ्रेश करें
                    }).addOnFailureListener(e -> {
                        Toast.makeText(this, "Update failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        loadElectionsFromFirebase();
                    });
                });
        } else {
            // अगर सिर्फ Deactivate कर रहे हैं, तो सीधे अपडेट करें
            db.collection("elections").document(election.getId())
                .update("active", false)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Election deactivated", Toast.LENGTH_SHORT).show();
                    loadElectionsFromFirebase();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
                    loadElectionsFromFirebase();
                });
        }
    }

    @Override
    public void onViewResults(Election election) {
        android.content.Intent intent = new android.content.Intent(this, ResultsActivity.class);
        intent.putExtra("ELECTION_ID", election.getId());
        intent.putExtra("IS_ADMIN", true);
        startActivity(intent);
    }

    @Override
    public void onDelete(Election election) {
        new android.app.AlertDialog.Builder(this)
            .setTitle("Delete Election")
            .setMessage("Are you sure you want to delete this election?")
            .setPositiveButton("Delete", (d, w) -> {
                db.collection("elections").document(election.getId()).delete()
                    .addOnSuccessListener(aVoid -> {
                        loadElectionsFromFirebase();
                        Toast.makeText(this, "Election deleted!", Toast.LENGTH_SHORT).show();
                    });
            })
            .setNegativeButton("Cancel", null)
            .show();
    }
}
