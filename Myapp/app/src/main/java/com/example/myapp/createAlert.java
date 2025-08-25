package com.example.myapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

public class createAlert extends AppCompatActivity {

    private EditText messageEt, dateEt;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_create_alert);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Find views
        messageEt = findViewById(R.id.message_et);
        dateEt = findViewById(R.id.date_et);
        Button backBtn = findViewById(R.id.back_btn);
        Button submitBtn = findViewById(R.id.submit_btn);

        // Date picker on click
        dateEt.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            int year = calendar.get(Calendar.YEAR);
            int month = calendar.get(Calendar.MONTH);
            int day = calendar.get(Calendar.DAY_OF_MONTH);

            DatePickerDialog datePickerDialog = new DatePickerDialog(createAlert.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        dateEt.setText(selectedYear + "-" + (selectedMonth + 1) + "-" + selectedDay);
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Submit button listener
        submitBtn.setOnClickListener(v -> {
            String message = messageEt.getText().toString().trim();
            String date = dateEt.getText().toString().trim();

            if (message.isEmpty() || date.isEmpty()) {
                Toast.makeText(createAlert.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> alert = new HashMap<>();
            alert.put("Message", message);
            alert.put("Date", date);

            db.collection("EmergencyAlert")
                    .add(alert)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(createAlert.this, "Emergency alert added successfully", Toast.LENGTH_SHORT).show();
                        // Optional: Clear fields
                        messageEt.setText("");
                        dateEt.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(createAlert.this, "Error adding alert: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Back button listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(createAlert.this, adminhome.class);
            startActivity(intent);
            finish();
        });
    }
}