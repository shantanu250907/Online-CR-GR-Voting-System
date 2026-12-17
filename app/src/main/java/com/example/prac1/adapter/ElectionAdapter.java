package com.example.prac1.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.R;
import com.example.prac1.model.Election;
import com.google.android.material.switchmaterial.SwitchMaterial;
import java.util.List;

public class ElectionAdapter extends RecyclerView.Adapter<ElectionAdapter.ElectionViewHolder> {

    private List<Election> elections;
    private OnElectionInteractionListener listener;

    public interface OnElectionInteractionListener {
        void onStatusToggle(Election election);
        void onDelete(Election election);
        void onViewResults(Election election);
    }

    public ElectionAdapter(List<Election> elections, OnElectionInteractionListener listener) {
        this.elections = elections;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ElectionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_election, parent, false);
        return new ElectionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ElectionViewHolder holder, int position) {
        Election election = elections.get(position);
        holder.tvTitle.setText(election.getTitle());
        holder.tvDesc.setText(election.getDescription());
        holder.tvDates.setText("Start: " + election.getStartDate() + " | End: " + election.getEndDate());
        
        holder.tvStatus.setText(election.isActive() ? "ACTIVE" : "INACTIVE");
        holder.tvStatus.setTextColor(election.isActive() ? 0xFF4CAF50 : 0xFFF44336);
        
        // Use OnClickListener instead of OnCheckedChangeListener to avoid loops and erratic behavior
        holder.switchStatus.setOnCheckedChangeListener(null);
        holder.switchStatus.setChecked(election.isActive());
        
        holder.switchStatus.setOnClickListener(v -> {
            if (listener != null) {
                listener.onStatusToggle(election);
            }
        });

        holder.btnResults.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewResults(election);
            }
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDelete(election);
            }
        });
    }

    @Override
    public int getItemCount() {
        return elections.size();
    }

    static class ElectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDates, tvStatus, tvDesc;
        SwitchMaterial switchStatus;
        ImageButton btnDelete;
        View btnResults;

        public ElectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvElectionTitle);
            tvDesc = itemView.findViewById(R.id.tvElectionDesc);
            tvDates = itemView.findViewById(R.id.tvElectionDates);
            tvStatus = itemView.findViewById(R.id.tvElectionStatus);
            switchStatus = itemView.findViewById(R.id.switchStatus);
            btnDelete = itemView.findViewById(R.id.btnDeleteElection);
            btnResults = itemView.findViewById(R.id.btnViewElectionResults);
        }
    }
}
