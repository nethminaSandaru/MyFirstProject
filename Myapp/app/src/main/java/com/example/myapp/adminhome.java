package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class adminhome extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adminhome);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Find views
        CardView makeAlertCard = findViewById(R.id.make_alert_card);
        CardView handleScheduleCard = findViewById(R.id.handle_schedule_card);
        CardView viewComplaintCard = findViewById(R.id.view_complaint_card);
        Button backBtn = findViewById(R.id.back_btn);

        // Set click listeners
        makeAlertCard.setOnClickListener(v -> {
            Intent intent = new Intent(adminhome.this, createAlert.class);
            startActivity(intent);
        });

        handleScheduleCard.setOnClickListener(v -> {
            Intent intent = new Intent(adminhome.this, HandleTrainSchedule.class);
            startActivity(intent);
        });

        viewComplaintCard.setOnClickListener(v -> {
            Intent intent = new Intent(adminhome.this, ViewComplaint.class);
            startActivity(intent);
        });

        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(adminhome.this, Adminlogin.class);
            startActivity(intent);
            finish();
        });
    }
}