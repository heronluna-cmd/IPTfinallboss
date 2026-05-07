package com.example.ipt;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StatusActivity extends AppCompatActivity {

    RecyclerView recyclerStatus;
    StatusAdapter adapter;
    List<Appointment> appointmentList;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_status);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }

        recyclerStatus = findViewById(R.id.recyclerStatus);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        appointmentList = new ArrayList<>();
        adapter = new StatusAdapter(appointmentList);

        recyclerStatus.setLayoutManager(new LinearLayoutManager(this));
        recyclerStatus.setAdapter(adapter);

        loadStatuses();
    }

    private void loadStatuses() {
        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("appointments")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    appointmentList.clear();

                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        Appointment appointment = new Appointment(
                                doc.getId(),
                                doc.getString("clientName"),
                                doc.getString("phone"),
                                doc.getString("date"),
                                doc.getString("time"),
                                doc.getString("status")
                        );

                        appointmentList.add(appointment);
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