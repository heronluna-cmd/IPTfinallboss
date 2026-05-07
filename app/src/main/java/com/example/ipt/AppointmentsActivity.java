package com.example.ipt;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import androidx.appcompat.widget.Toolbar;



public class AppointmentsActivity extends AppCompatActivity {

    RecyclerView recyclerAppointments;
    AppointmentAdapter adapter;
    List<Appointment> appointmentList;

    FirebaseFirestore db;
    FirebaseAuth auth;

    Chip chipAll, chipUpcoming, chipPast, chipCancelled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        recyclerAppointments = findViewById(R.id.recyclerAppointments);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        chipAll = findViewById(R.id.chipAll);
        chipUpcoming = findViewById(R.id.chipUpcoming);
        chipPast = findViewById(R.id.chipPast);
        chipCancelled = findViewById(R.id.chipCancelled);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        appointmentList = new ArrayList<>();
        adapter = new AppointmentAdapter(appointmentList);

        recyclerAppointments.setLayoutManager(new LinearLayoutManager(this));
        recyclerAppointments.setAdapter(adapter);

        loadAppointments("all");

        chipAll.setOnClickListener(v -> loadAppointments("all"));
        chipUpcoming.setOnClickListener(v -> loadAppointments("pending"));
        chipPast.setOnClickListener(v -> loadAppointments("done"));
        chipCancelled.setOnClickListener(v -> loadAppointments("cancelled"));
    }

    private void loadAppointments(String filter) {
        appointmentList.clear();

        String uid = auth.getCurrentUser().getUid();

        db.collection("appointments")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {

                        String status = doc.getString("status");

                        if (!filter.equals("all") && !filter.equals(status)) continue;

                        Appointment appt = new Appointment(
                                doc.getId(), // 🔥 THIS IS IMPORTANT
                                doc.getString("clientName"),
                                doc.getString("phone"),
                                doc.getString("date"),
                                doc.getString("time"),
                                status
                        );


                        appointmentList.add(appt);
                    }

                    adapter.notifyDataSetChanged();
                });


    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}