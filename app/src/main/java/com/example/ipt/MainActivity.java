package com.example.ipt;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class MainActivity extends AppCompatActivity {

    TextView tvUserName, tvTotalAppointments, tvUpcomingCount;
    MaterialButton btnNewBooking, btnMyAppointments, btnStatus, btnProfile;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvUserName = findViewById(R.id.tvUserName);
        tvTotalAppointments = findViewById(R.id.tvTotalAppointments);
        tvUpcomingCount = findViewById(R.id.tvUpcomingCount);

        btnNewBooking = findViewById(R.id.btnNewBooking);
        btnMyAppointments = findViewById(R.id.btnMyAppointments);
        btnStatus = findViewById(R.id.btnStatus);
        btnProfile = findViewById(R.id.btnProfile);

        loadUserName();
        loadAppointmentCounts();

        btnNewBooking.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, BookActivity.class));
        });

        btnMyAppointments.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, AppointmentsActivity.class));
        });

        btnStatus.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, StatusActivity.class));
        });

        btnProfile.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ProfileActivity.class));
        });
    }

    private void loadUserName() {
        if (auth.getCurrentUser() == null) {
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
            return;
        }

        String uid = auth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String fullName = documentSnapshot.getString("fullName");
                        tvUserName.setText(fullName != null ? fullName : "User");
                    } else {
                        tvUserName.setText("User");
                    }
                })
                .addOnFailureListener(e -> tvUserName.setText("User"));
    }

    private void loadAppointmentCounts() {
        if (auth.getCurrentUser() == null) return;

        String uid = auth.getCurrentUser().getUid();

        db.collection("appointments")
                .whereEqualTo("userId", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    int total = querySnapshot.size();

                    tvTotalAppointments.setText(String.valueOf(total));
                    tvUpcomingCount.setText(String.valueOf(total));
                })
                .addOnFailureListener(e -> {
                    tvTotalAppointments.setText("0");
                    tvUpcomingCount.setText("0");
                });
    }
}