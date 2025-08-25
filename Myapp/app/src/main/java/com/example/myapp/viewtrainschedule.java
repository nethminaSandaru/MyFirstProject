package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

public class viewtrainschedule extends AppCompatActivity {

    private FirebaseFirestore db;
    private TableLayout tableLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_viewtrainschedule);

        db = FirebaseFirestore.getInstance();
        tableLayout = findViewById(R.id.table_layout);
        Button backBtn = findViewById(R.id.back_btn);

        // Apply animation to description text
        TextView descriptionTv = findViewById(R.id.description_tv);
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.animation_text_style);
        if (animation != null) {
            descriptionTv.startAnimation(animation);
        } else {
            Toast.makeText(this, "Animation resource not found", Toast.LENGTH_SHORT).show();
        }

        // Load data from Firestore
        loadTrainSchedules();

        // Back button listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(viewtrainschedule.this, home.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadTrainSchedules() {
        db.collection("TrainSchedule")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String trainId = document.getString("TrainId");
                            String trainName = document.getString("TrainName");
                            String trainType = document.getString("TrainType");
                            String startStation = document.getString("StartStation");
                            String destination = document.getString("Destination");
                            String duration = document.getString("Duration");
                            String availableClass = document.getString("AvailableClass");
                            String status = document.getString("Status");

                            // Create a new row
                            TableRow row = new TableRow(this);
                            row.setLayoutParams(new TableLayout.LayoutParams(
                                    TableLayout.LayoutParams.MATCH_PARENT,
                                    TableLayout.LayoutParams.WRAP_CONTENT));
                            row.setPadding(0, 8, 0, 8);

                            // Add TextViews for each column
                            row.addView(createTextView(trainId));
                            row.addView(createTextView(trainName));
                            row.addView(createTextView(trainType));
                            row.addView(createTextView(startStation));
                            row.addView(createTextView(destination));
                            row.addView(createTextView(duration));
                            row.addView(createTextView(availableClass));
                            row.addView(createTextView(status));

                            // Add row to table
                            tableLayout.addView(row);
                        }
                    } else {
                        Toast.makeText(viewtrainschedule.this, "Error loading train schedules", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private TextView createTextView(String text) {
        TextView textView = new TextView(this);
        textView.setLayoutParams(new TableRow.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1f));
        textView.setText(text);
        textView.setGravity(Gravity.CENTER);
        textView.setPadding(8, 8, 8, 8);
        return textView;
    }
}