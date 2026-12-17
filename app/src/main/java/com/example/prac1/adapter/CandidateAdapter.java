package com.example.prac1.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.R;
import com.example.prac1.model.Candidate;
import java.util.List;

public class CandidateAdapter extends RecyclerView.Adapter<CandidateAdapter.CandidateViewHolder> {

    private List<Candidate> candidates;
    private OnCandidateClickListener listener;

    public interface OnCandidateClickListener {
        void onProfileClick(Candidate candidate);
    }

    public CandidateAdapter(List<Candidate> candidates, OnCandidateClickListener listener) {
        this.candidates = candidates;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CandidateViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_candidate, parent, false);
        return new CandidateViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CandidateViewHolder holder, int position) {
        Candidate candidate = candidates.get(position);
        holder.tvName.setText(candidate.getName());
        holder.tvRoll.setText("Roll No: " + candidate.getStudentId());
        holder.tvDiv.setText("Division: " + candidate.getDivision());
        
        // Dynamic styling based on position to match the UI image
        int colorStrip, colorBg;
        if (position % 3 == 0) {
            colorStrip = holder.itemView.getContext().getResources().getColor(R.color.card_strip_purple);
            colorBg = holder.itemView.getContext().getResources().getColor(R.color.btn_bg_purple);
        } else if (position % 3 == 1) {
            colorStrip = holder.itemView.getContext().getResources().getColor(R.color.card_strip_blue);
            colorBg = holder.itemView.getContext().getResources().getColor(R.color.btn_bg_blue);
        } else {
            colorStrip = holder.itemView.getContext().getResources().getColor(R.color.card_strip_green);
            colorBg = holder.itemView.getContext().getResources().getColor(R.color.btn_bg_green);
        }

        holder.accentStrip.setBackgroundColor(colorStrip);
        holder.viewImageBg.getBackground().setTint(colorBg);
        holder.ivPhoto.setColorFilter(colorStrip);
        holder.btnProfile.getBackground().setTint(colorBg);
        holder.tvBtnText.setTextColor(colorStrip);
        holder.ivBtnArrow.setColorFilter(colorStrip);

        holder.btnProfile.setOnClickListener(v -> listener.onProfileClick(candidate));
    }

    @Override
    public int getItemCount() {
        return candidates.size();
    }

    static class CandidateViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvRoll, tvDiv, tvBtnText, tvElection;
        ImageView ivPhoto, ivBtnArrow;
        View btnProfile, accentStrip, viewImageBg;

        public CandidateViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCandidateName);
            tvRoll = itemView.findViewById(R.id.tvCandidateRoll);
            tvDiv = itemView.findViewById(R.id.tvCandidateDiv);
            tvElection = itemView.findViewById(R.id.tvCandidateElection);
            ivPhoto = itemView.findViewById(R.id.ivCandidatePhoto);
            btnProfile = itemView.findViewById(R.id.btnViewProfile);
            accentStrip = itemView.findViewById(R.id.viewAccentStrip);
            viewImageBg = itemView.findViewById(R.id.viewImageBg);
            tvBtnText = itemView.findViewById(R.id.tvBtnText);
            ivBtnArrow = itemView.findViewById(R.id.ivBtnArrow);
        }
    }
}
