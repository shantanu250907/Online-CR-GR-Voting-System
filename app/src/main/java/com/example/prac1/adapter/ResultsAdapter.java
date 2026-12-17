package com.example.prac1.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.R;
import com.example.prac1.model.CandidateResult;
import java.util.List;

public class ResultsAdapter extends RecyclerView.Adapter<ResultsAdapter.ResultViewHolder> {

    private List<CandidateResult> results;

    public ResultsAdapter(List<CandidateResult> results) {
        this.results = results;
    }

    @NonNull
    @Override
    public ResultViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_result, parent, false);
        return new ResultViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResultViewHolder holder, int position) {
        CandidateResult result = results.get(position);
        holder.tvName.setText(result.getCandidateName());
        holder.tvVoteCount.setText(String.valueOf(result.getVoteCount()));
        holder.pbVoteShare.setProgress(result.getPercentage());
    }

    @Override
    public int getItemCount() {
        return results.size();
    }

    static class ResultViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvVoteCount;
        ProgressBar pbVoteShare;

        public ResultViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCandidateName);
            tvVoteCount = itemView.findViewById(R.id.tvVoteCount);
            pbVoteShare = itemView.findViewById(R.id.pbVoteShare);
        }
    }
}
