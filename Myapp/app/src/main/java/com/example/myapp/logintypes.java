package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;

public class logintypes extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_logintypes);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Load GIF with Glide if added (optional for better GIF handling)
        ImageView gifImage = findViewById(R.id.gif_image);
        Glide.with(this).asGif().load(R.drawable.trainnew).into(gifImage);

        // Set up button clicks (example: show toast; replace with Intents to actual login activities if needed)
        Button passengerButton = findViewById(R.id.passenger_button);
        passengerButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(logintypes.this, "Navigating to Passenger Login", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(logintypes.this, login.class);
                startActivity(intent);
            }
        });

        Button staffButton = findViewById(R.id.staff_button);
        staffButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(logintypes.this, "Navigating to Staff Login", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(logintypes.this, Adminlogin.class);
                startActivity(intent);
            }
        });
    }
}