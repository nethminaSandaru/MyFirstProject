package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class viewalert extends AppCompatActivity {

    private FirebaseFirestore db;
    private ViewFlipper messageFlipper;
    private LinearLayout alertsContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewalert);

        db = FirebaseFirestore.getInstance();
        messageFlipper = findViewById(R.id.message_flipper);
        alertsContainer = findViewById(R.id.alerts_container);
        Button backBtn = findViewById(R.id.back_btn);

        // Set up flipper animations
        messageFlipper.setInAnimation(AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left));
        messageFlipper.setOutAnimation(AnimationUtils.loadAnimation(this, android.R.anim.slide_out_right));
        messageFlipper.setFlipInterval(3000); // Flip every 3 seconds

        // Load alerts
        loadAlerts();

        // Back button
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(viewalert.this,home.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadAlerts() {
        db.collection("EmergencyAlert")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String date = document.getString("Date");
                            String message = document.getString("Message");

                            // Add to slideshow (message only)
                            TextView messageTv = new TextView(this);
                            messageTv.setText(message);
                            messageTv.setTextSize(18f);
                            messageTv.setGravity(android.view.Gravity.CENTER);
                            messageFlipper.addView(messageTv);

                            // Add to bottom list (date and message)
                            TextView alertTv = new TextView(this);
                            alertTv.setText("Date: " + date + "\nMessage: " + message + "\n\n");
                            alertTv.setTextSize(16f);
                            alertsContainer.addView(alertTv);
                        }

                        // Start flipping if there are views
                        if (messageFlipper.getChildCount() > 0) {
                            messageFlipper.startFlipping();
                        }
                    } else {
                        Toast.makeText(viewalert.this, "Error loading alerts", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}