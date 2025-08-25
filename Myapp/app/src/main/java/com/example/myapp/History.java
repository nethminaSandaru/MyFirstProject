package com.example.myapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class History extends AppCompatActivity {

    private static final String TAG = "HistoryActivity";
    private FirebaseAuth auth;
    private FirebaseUser user;
    private FirebaseFirestore db;
    private TextView bookingHistoryText;
    private Button backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        bookingHistoryText = findViewById(R.id.booking_history_text);
        backBtn = findViewById(R.id.back_btn);

        // Load current user
        user = auth.getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "No authenticated user");
            bookingHistoryText.setText("Please log in to view history.");
            finish();
            return;
        }

        // Load GIF using Glide with explicit cast and error handling
        ImageView gifView = findViewById(R.id.history_gif);
        try {
            Glide.with(this).load(R.drawable.search).into(gifView); // Replace with your GIF file name
            Log.d(TAG, "GIF loaded successfully");
        } catch (Exception e) {
            Log.e(TAG, "Failed to load GIF: " + e.getMessage());
            Toast.makeText(this, "Failed to load GIF", Toast.LENGTH_SHORT).show();
        }

        // Load history data
        loadHistoryData();

        // Back button click listener
        backBtn.setOnClickListener(v -> {
            finish(); // Return to previous activity (passengerdashbord)
        });
    }

    private void loadHistoryData() {
        if (user != null) {
            String email = user.getEmail(); // Get the logged-in user's email
            bookingHistoryText.setText("Loading history...");

            // Fetch Booking data based on email
            db.collection("Booking")
                    .whereEqualTo("Email", email)
                    .get()
                    .addOnCompleteListener(task -> {
                        List<String> history = new ArrayList<>();
                        if (task.isSuccessful() && task.getResult() != null) {
                            Log.d(TAG, "Booking query returned " + task.getResult().size() + " documents");
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                Log.d(TAG, "Booking document: " + document.getData());
                                String bookingId = document.getString("bookingId");
                                String date = document.getString("Date");
                                String details = document.getString("details");
                                String status = document.getString("status");
                                if (bookingId != null && date != null && details != null) {
                                    history.add("Booking ID: " + bookingId + "\nDate: " + date + "\nDetails: " + details + "\nStatus: " + status + "\n\n");
                                } else {
                                    history.add("Partial Booking Data: " + document.getData() + "\n\n");
                                }
                            }
                        } else {
                            Log.e(TAG, "Error fetching booking history: " + task.getException());
                            history.add("Error loading bookings: " + task.getException().getMessage() + "\n\n");
                        }

                        // Fetch Buy data based on email
                        db.collection("buy")
                                .whereEqualTo("Email", email)
                                .get()
                                .addOnCompleteListener(buyTask -> {
                                    if (buyTask.isSuccessful() && buyTask.getResult() != null) {
                                        Log.d(TAG, "Buy query returned " + buyTask.getResult().size() + " documents");
                                        for (QueryDocumentSnapshot document : buyTask.getResult()) {
                                            Log.d(TAG, "Buy document: " + document.getData());
                                            String buyId = document.getString("buyId");
                                            String date = document.getString("Date");
                                            String details = document.getString("details");
                                            String status = document.getString("status");
                                            if (buyId != null && date != null && details != null) {
                                                history.add("Buy ID: " + buyId + "\nDate: " + date + "\nDetails: " + details + "\nStatus: " + status + "\n\n");
                                            } else {
                                                history.add("Partial Buy Data: " + document.getData() + "\n\n");
                                            }
                                        }
                                    } else {
                                        Log.e(TAG, "Error fetching buy history: " + buyTask.getException());
                                        history.add("Error loading buys: " + buyTask.getException().getMessage() + "\n\n");
                                    }

                                    // Update UI with all history
                                    if (!history.isEmpty()) {
                                        bookingHistoryText.setText(String.join("", history));
                                    } else {
                                        bookingHistoryText.setText("No booking or buy history found for email: " + email);
                                    }
                                });
                    });
        } else {
            Log.e(TAG, "User is null when loading history");
            bookingHistoryText.setText("User not logged in.");
        }
    }
}