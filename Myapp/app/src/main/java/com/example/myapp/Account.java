package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

public class Account extends AppCompatActivity {

    private static final String TAG = "AccountActivity";
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private CircleImageView profileIv;
    private TextView emailText, usernameText, phoneText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_account);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firestore and Auth
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Initialize UI components
        profileIv = findViewById(R.id.profile_iv);
        emailText = findViewById(R.id.email_text);
        usernameText = findViewById(R.id.username_text);
        phoneText = findViewById(R.id.phone_text);
        Button backBtn = findViewById(R.id.back_btn);

        // Load account details
        loadAccountDetails();

        // Back button click listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Account.this, passengerdashbord.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadAccountDetails() {
        if (auth.getCurrentUser() != null) {
            String email = auth.getCurrentUser().getEmail();
            emailText.setText(email); // Set email directly from auth
            Log.d(TAG, "Loading data for email: " + email);

            db.collection("Passenger")
                    .whereEqualTo("email", email)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (!querySnapshot.isEmpty()) {
                                // Get the first matching document
                                String name = querySnapshot.getDocuments().get(0).getString("name");
                                String phone = querySnapshot.getDocuments().get(0).getString("phone");
                                String profilePhoto = querySnapshot.getDocuments().get(0).getString("profilephoto");

                                // Update UI
                                usernameText.setText(name != null ? name : "N/A"); // Using 'name' as intended
                                phoneText.setText(phone != null ? phone : "N/A");

                                // Load profile photo if available
                                if (profilePhoto != null && !profilePhoto.isEmpty()) {
                                    Log.d(TAG, "Loading profile photo: " + profilePhoto);
                                    Glide.with(this).load(profilePhoto).into(profileIv);
                                } else {
                                    Log.w(TAG, "No profile photo URL found, using default");
                                    profileIv.setImageResource(R.drawable.img_2); // Fallback
                                }
                            } else {
                                Toast.makeText(this, "No account details found for email: " + email, Toast.LENGTH_SHORT).show();
                                Log.w(TAG, "No documents found for email: " + email);
                            }
                        } else {
                            Toast.makeText(this, "Error loading account details: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            Log.e(TAG, "Error querying Firestore: " + task.getException().getMessage());
                        }
                    });
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            Log.e(TAG, "No authenticated user");
        }
    }
}