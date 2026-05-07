package com.example.ipt;

import android.app.AlertDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class StatusAdapter extends RecyclerView.Adapter<StatusAdapter.ViewHolder> {

    List<Appointment> list;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public StatusAdapter(List<Appointment> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvDate, tvTime, tvStatus;
        Button btnCancel;

        public ViewHolder(View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnCancel = itemView.findViewById(R.id.btnCancel);
        }
    }

    @Override
    public StatusAdapter.ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_status, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(StatusAdapter.ViewHolder holder, int position) {
        Appointment a = list.get(position);

        holder.tvName.setText(a.getName());
        holder.tvDate.setText(a.getDate());
        holder.tvTime.setText(a.getTime());
        holder.tvStatus.setText(a.getStatus());

        switch (a.getStatus()) {
            case "pending":
                holder.tvStatus.setTextColor(0xFFFFA000);
                break;

            case "done":
                holder.tvStatus.setTextColor(0xFF4CAF50);
                break;

            case "cancelled":
                holder.tvStatus.setTextColor(0xFFD32F2F);
                break;
        }

        if ("cancelled".equals(a.getStatus())) {
            holder.btnCancel.setEnabled(false);
            holder.btnCancel.setText("Already Cancelled");
        } else {
            holder.btnCancel.setEnabled(true);
            holder.btnCancel.setText("Cancel Appointment");
        }

        holder.btnCancel.setOnClickListener(v -> {
            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Cancel Appointment")
                    .setMessage("Are you sure you want to cancel this appointment?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        db.collection("appointments")
                                .document(a.getId())
                                .update("status", "cancelled")
                                .addOnSuccessListener(unused -> {
                                    a.setStatus("cancelled");
                                    notifyItemChanged(holder.getAdapterPosition());

                                    Toast.makeText(
                                            holder.itemView.getContext(),
                                            "Appointment cancelled",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}