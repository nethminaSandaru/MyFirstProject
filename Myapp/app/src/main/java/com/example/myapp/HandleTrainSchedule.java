package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class HandleTrainSchedule extends AppCompatActivity {

    private EditText trainNameEt, trainIdEt, durationEt, availableClassEt, statusEt;
    private Spinner trainTypeSp, startStationSp, destinationSp;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_handle_train_schedule);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Find views
        trainNameEt = findViewById(R.id.train_name_et);
        trainIdEt = findViewById(R.id.train_id_et);
        trainTypeSp = findViewById(R.id.train_type_sp);
        startStationSp = findViewById(R.id.start_station_sp);
        destinationSp = findViewById(R.id.destination_sp);
        durationEt = findViewById(R.id.duration_et);
        availableClassEt = findViewById(R.id.available_class_et);
        statusEt = findViewById(R.id.status_et);
        Button addBtn = findViewById(R.id.add_btn);
        Button backBtn = findViewById(R.id.back_btn);

        // Set up spinners
        ArrayAdapter<CharSequence> trainTypeAdapter = ArrayAdapter.createFromResource(this,
                R.array.train_types_array, android.R.layout.simple_spinner_item);
        trainTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        trainTypeSp.setAdapter(trainTypeAdapter);

        ArrayAdapter<CharSequence> stationAdapter = ArrayAdapter.createFromResource(this,
                R.array.stations_array, android.R.layout.simple_spinner_item);
        stationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        startStationSp.setAdapter(stationAdapter);
        destinationSp.setAdapter(stationAdapter);

        // Add button listener
        addBtn.setOnClickListener(v -> {
            String trainName = trainNameEt.getText().toString().trim();
            String trainId = trainIdEt.getText().toString().trim();
            String trainType = trainTypeSp.getSelectedItem().toString();
            String startStation = startStationSp.getSelectedItem().toString();
            String destination = destinationSp.getSelectedItem().toString();
            String duration = durationEt.getText().toString().trim();
            String availableClass = availableClassEt.getText().toString().trim();
            String status = statusEt.getText().toString().trim();

            if (trainName.isEmpty() || trainId.isEmpty() || duration.isEmpty() || availableClass.isEmpty() || status.isEmpty()) {
                Toast.makeText(HandleTrainSchedule.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> trainSchedule = new HashMap<>();
            trainSchedule.put("AvailableClass", availableClass);
            trainSchedule.put("Destination", destination);
            trainSchedule.put("Duration", duration);
            trainSchedule.put("StartStation", startStation);
            trainSchedule.put("Status", status);
            trainSchedule.put("TrainId", trainId);
            trainSchedule.put("TrainName", trainName);
            trainSchedule.put("TrainType", trainType);

            db.collection("TrainSchedule")
                    .add(trainSchedule)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(HandleTrainSchedule.this, "Train schedule added successfully", Toast.LENGTH_SHORT).show();
                        // Clear fields
                        trainNameEt.setText("");
                        trainIdEt.setText("");
                        durationEt.setText("");
                        availableClassEt.setText("");
                        statusEt.setText("");
                        trainTypeSp.setSelection(0);
                        startStationSp.setSelection(0);
                        destinationSp.setSelection(0);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(HandleTrainSchedule.this, "Error adding train schedule: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Back button listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(HandleTrainSchedule.this, adminhome.class);
            startActivity(intent);
            finish();
        });
    }
}