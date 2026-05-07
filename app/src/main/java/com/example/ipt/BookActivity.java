package com.example.ipt;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class BookActivity extends AppCompatActivity {

    TextInputEditText etClientName, etPhone, etDate, etTime;
    MaterialButton btnConfirmBooking;

    FirebaseFirestore db;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book);

        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();


        etClientName = findViewById(R.id.etClientName);
        etPhone = findViewById(R.id.etPhone);
        etDate = findViewById(R.id.etDate);
        etTime = findViewById(R.id.etTime);
        btnConfirmBooking = findViewById(R.id.btnConfirmBooking);

        // DATE PICKER
        etDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) ->
                            etDate.setText(dayOfMonth + "/" + (month + 1) + "/" + year),
                    c.get(Calendar.YEAR),
                    c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // TIME PICKER
        etTime.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this,
                    (view, hour, minute) ->
                            etTime.setText(hour + ":" + minute),
                    c.get(Calendar.HOUR_OF_DAY),
                    c.get(Calendar.MINUTE),
                    true).show();
        });

        btnConfirmBooking.setOnClickListener(v -> saveBooking());
    }

    private void saveBooking() {
        String name = etClientName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String time = etTime.getText().toString().trim();

        if (name.isEmpty()) {
            etClientName.setError("Required");
            return;
        }

        if (phone.isEmpty()) {
            etPhone.setError("Required");
            return;
        }

        if (date.isEmpty()) {
            etDate.setError("Select date");
            return;
        }

        if (time.isEmpty()) {
            etTime.setError("Select time");
            return;
        }

        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> booking = new HashMap<>();
        booking.put("clientName", name);
        booking.put("phone", phone);
        booking.put("date", date);
        booking.put("time", time);
        booking.put("userId", userId);
        booking.put("status", "pending");

        db.collection("appointments")
                .add(booking)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(this, "Booking Saved!", Toast.LENGTH_SHORT).show();
                    finish(); // go back to main
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}