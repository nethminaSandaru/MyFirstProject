package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import de.hdodenhof.circleimageview.CircleImageView;

public class passengerdashbord extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private CircleImageView profileIv;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_passengerdashbord);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        profileIv = findViewById(R.id.profile_iv);
        CardView accountCard = findViewById(R.id.account_card);
        CardView privacyCard = findViewById(R.id.privacy_card);
        CardView historyCard = findViewById(R.id.history_card);
        Button backBtn = findViewById(R.id.back_btn);

        // Load profile photo
        loadProfilePhoto();

        // Click listeners
        accountCard.setOnClickListener(v -> {
            startActivity(new Intent(passengerdashbord.this, Account.class));
        });

        privacyCard.setOnClickListener(v -> {
            startActivity(new Intent(passengerdashbord.this, Privacy.class));
        });

        historyCard.setOnClickListener(v -> {
            startActivity(new Intent(passengerdashbord.this, History.class));
        });

        backBtn.setOnClickListener(v -> {
            finish(); // Or navigate to specific previous activity
        });
    }

    private void loadProfilePhoto() {
        if (auth.getCurrentUser() != null) {
            String email = auth.getCurrentUser().getEmail();
            db.collection("Passenger")
                    .whereEqualTo("email", email)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            QuerySnapshot querySnapshot = task.getResult();
                            if (!querySnapshot.isEmpty()) {
                                String profilePhoto = querySnapshot.getDocuments().get(0).getString("profilephoto");
                                if (profilePhoto != null && !profilePhoto.isEmpty()) {
                                    Glide.with(this).load(profilePhoto).into(profileIv);
                                }
                            }
                        } else {
                            Toast.makeText(this, "Error loading profile", Toast.LENGTH_SHORT).show();
                        }
                    });
        }
    }
}