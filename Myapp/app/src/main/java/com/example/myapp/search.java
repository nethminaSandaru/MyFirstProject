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

public class search extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_search);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize cards and button
        CardView viewEmergencyAlertCard = findViewById(R.id.view_emergency_alert_card);
        CardView viewTrainScheduleCard = findViewById(R.id.view_train_schedule_card);
        CardView buyCard = findViewById(R.id.buy_card);
        CardView bookingCard = findViewById(R.id.booking_card);
        Button backBtn = findViewById(R.id.back_btn);

        // Set click listeners
        viewEmergencyAlertCard.setOnClickListener(v -> {
            // Start Emergency Alert activity
            Intent intent = new Intent(search.this,viewalert.class); // Replace with actual class
            startActivity(intent);
        });

        viewTrainScheduleCard.setOnClickListener(v -> {
            // Start Train Schedule activity
            Intent intent = new Intent(search.this,viewtrainschedule.class); // Replace with actual class
            startActivity(intent);
        });

        buyCard.setOnClickListener(v -> {
            // Start Buy activity
            Intent intent = new Intent(search.this,buy.class); // Replace with actual class
            startActivity(intent);
        });

        bookingCard.setOnClickListener(v -> {
            // Start Booking activity
            Intent intent = new Intent(search.this,Booking.class); // Replace with actual class
            startActivity(intent);
        });

        // Back button functionality
        backBtn.setOnClickListener(v -> onBackPressed());
    }
}