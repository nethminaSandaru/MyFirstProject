package com.example.myapp;

import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ViewComplaint extends AppCompatActivity {

    private static final String TAG = "ViewComplaintActivity";
    private FirebaseFirestore db;
    private RecyclerView recyclerView;
    private ComplaintAdapter adapter;
    private List<Complaint> complaintList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_complaint);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        recyclerView = findViewById(R.id.recycler_view_complaints);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        complaintList = new ArrayList<>();
        adapter = new ComplaintAdapter(complaintList);
        recyclerView.setAdapter(adapter);

        // Initialize and set click listener for back button
        Button backBtn = findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> onBackPressed());

        // Load complaints
        loadComplaints();
    }

    private void loadComplaints() {
        db.collection("ContactUs")
                .orderBy("timestamp", Query.Direction.DESCENDING) // Sort by latest first
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        complaintList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String username = document.getString("username");
                            String email = document.getString("email");
                            String message = document.getString("message");
                            Long timestampLong = document.getLong("timestamp");
                            String date = "";
                            if (timestampLong != null) {
                                Date dateObj = new Date(timestampLong);
                                SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy HH:mm", Locale.getDefault());
                                date = sdf.format(dateObj);
                            }
                            complaintList.add(new Complaint(username, email, message, date));
                        }
                        adapter.notifyDataSetChanged();
                        if (complaintList.isEmpty()) {
                            Toast.makeText(this, "No complaints found", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Log.e(TAG, "Error fetching complaints: " + task.getException());
                        Toast.makeText(this, "Error loading complaints", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Inner class for Complaint model
    public static class Complaint {
        private String username;
        private String email;
        private String message;
        private String date;

        public Complaint(String username, String email, String message, String date) {
            this.username = username;
            this.email = email;
            this.message = message;
            this.date = date;
        }

        public String getUsername() {
            return username;
        }

        public String getEmail() {
            return email;
        }

        public String getMessage() {
            return message;
        }

        public String getDate() {
            return date;
        }
    }
}