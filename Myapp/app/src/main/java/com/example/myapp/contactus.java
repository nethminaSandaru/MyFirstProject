package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.firestore.FirebaseFirestore;

public class contactus extends AppCompatActivity {

    private EditText editTextUsername, editTextEmail, editTextMessage;
    private Button buttonEnter, buttonBack;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_contactus);

        // Initialize Firestore
        db = FirebaseFirestore.getInstance();

        // Initialize UI components
        editTextUsername = findViewById(R.id.editTextText);
        editTextEmail = findViewById(R.id.editTextText2);
        editTextMessage = findViewById(R.id.editTextText3);
        buttonEnter = findViewById(R.id.button5);
        buttonBack = findViewById(R.id.button6);

        // Set up window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Enter button click listener
        buttonEnter.setOnClickListener(v -> {
            String username = editTextUsername.getText().toString().trim();
            String email = editTextEmail.getText().toString().trim();
            String message = editTextMessage.getText().toString().trim();

            // Validate inputs
            if (username.isEmpty() || email.isEmpty() || message.isEmpty()) {
                Toast.makeText(contactus.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Create a data map
            java.util.HashMap<String, Object> contactData = new java.util.HashMap<>();
            contactData.put("username", username);
            contactData.put("email", email);
            contactData.put("message", message);
            contactData.put("timestamp", java.lang.System.currentTimeMillis());

            // Save to Firestore
            db.collection("ContactUs")
                    .add(contactData)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(contactus.this, "Message sent successfully", Toast.LENGTH_SHORT).show();
                        // Clear fields
                        editTextUsername.setText("");
                        editTextEmail.setText("");
                        editTextMessage.setText("");
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(contactus.this, "Failed to send message: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Back button click listener
        buttonBack.setOnClickListener(v -> {
            Intent intent = new Intent(contactus.this, home.class);
            startActivity(intent);
            finish();
        });
    }
}