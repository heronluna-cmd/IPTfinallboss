package com.example.ipt;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.List;

public class AppointmentAdapter extends RecyclerView.Adapter<AppointmentAdapter.ViewHolder> {

    List<Appointment> list;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public AppointmentAdapter(List<Appointment> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvDate, tvTime, tvStatus;
        Button btnEdit, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvName);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvStatus = itemView.findViewById(R.id.tvStatus);

            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_appointment, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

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

            holder.btnEdit.setEnabled(false);
            holder.btnDelete.setEnabled(false);

            holder.btnEdit.setAlpha(0.5f);
            holder.btnDelete.setAlpha(0.5f);

        } else {

            holder.btnEdit.setEnabled(true);
            holder.btnDelete.setEnabled(true);

            holder.btnEdit.setAlpha(1f);
            holder.btnDelete.setAlpha(1f);
        }

        // DELETE
        holder.btnDelete.setOnClickListener(v -> {

            new AlertDialog.Builder(holder.itemView.getContext())
                    .setTitle("Delete Appointment")
                    .setMessage("Are you sure you want to delete this?")
                    .setPositiveButton("Yes", (dialog, which) -> {

                        db.collection("appointments")
                                .document(a.getId())
                                .delete()
                                .addOnSuccessListener(unused -> {

                                    list.remove(position);

                                    notifyItemRemoved(position);

                                    Toast.makeText(
                                            holder.itemView.getContext(),
                                            "Deleted successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    })
                    .setNegativeButton("No", null)
                    .show();
        });

        // EDIT DATE
        holder.btnEdit.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    holder.itemView.getContext(),
                    (view, selectedYear, selectedMonth, selectedDay) -> {

                        String newDate = selectedYear + "-"
                                + String.format("%02d", selectedMonth + 1)
                                + "-"
                                + String.format("%02d", selectedDay);

                        db.collection("appointments")
                                .document(a.getId())
                                .update("date", newDate)
                                .addOnSuccessListener(unused -> {

                                    a.setDate(newDate);

                                    notifyItemChanged(position);

                                    Toast.makeText(
                                            holder.itemView.getContext(),
                                            "Date updated successfully",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    },
                    year,
                    month,
                    day
            );

            datePickerDialog.show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}