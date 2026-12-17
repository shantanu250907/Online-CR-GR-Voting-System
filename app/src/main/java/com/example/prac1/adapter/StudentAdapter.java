package com.example.prac1.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.prac1.R;
import com.example.prac1.model.Student;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    private List<Student> students;
    private java.util.Map<String, String> votedDetails = new java.util.HashMap<>();

    public StudentAdapter(List<Student> students) {
        this.students = students;
    }

    public void setVotedDetails(java.util.Map<String, String> votedDetails) {
        this.votedDetails = votedDetails;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.tvName.setText(student.getName());
        holder.tvId.setText("Roll No: " + student.getStudentId());
        holder.tvDiv.setText("Division: " + student.getDivision());
        
        // Dynamic styling based on position
        int accentColor;
        if (position % 3 == 0) {
            accentColor = holder.itemView.getContext().getResources().getColor(R.color.student_accent_purple);
        } else if (position % 3 == 1) {
            accentColor = holder.itemView.getContext().getResources().getColor(R.color.student_accent_blue);
        } else {
            accentColor = holder.itemView.getContext().getResources().getColor(R.color.student_accent_teal);
        }
        
        holder.accentStrip.setBackgroundColor(accentColor);
        holder.viewImageBg.getBackground().setTint(accentColor);
        holder.viewImageBg.setAlpha(0.2f); 
        holder.ivPhoto.setColorFilter(accentColor);
        
        // Show Vote Status and Election Info
        if (votedDetails.containsKey(student.getStudentId())) {
            String electionName = votedDetails.get(student.getStudentId());
            holder.tvVoteStatus.setText("VOTED IN: " + electionName);
            holder.tvVoteStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    holder.itemView.getContext().getResources().getColor(R.color.status_voted)));
        } else {
            holder.tvVoteStatus.setText("NOT VOTED");
            holder.tvVoteStatus.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    android.graphics.Color.parseColor("#757575"))); // Gray
        }

        holder.btnDelete.setOnClickListener(v -> {
            if (holder.itemView.getContext() instanceof com.example.prac1.ManageStudentsActivity) {
                ((com.example.prac1.ManageStudentsActivity) holder.itemView.getContext()).deleteStudent(student);
            }
        });
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    static class StudentViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvId, tvDiv, tvVoteStatus;
        ImageView ivPhoto;
        View btnDelete, accentStrip, viewImageBg;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvStudentName);
            tvId = itemView.findViewById(R.id.tvStudentId);
            tvDiv = itemView.findViewById(R.id.tvStudentDiv);
            tvVoteStatus = itemView.findViewById(R.id.tvVoteStatus);
            ivPhoto = itemView.findViewById(R.id.ivStudentPhoto);
            btnDelete = itemView.findViewById(R.id.btnDeleteStudent);
            accentStrip = itemView.findViewById(R.id.viewStudentAccentStrip);
            viewImageBg = itemView.findViewById(R.id.viewStudentImageBg);
        }
    }
}
