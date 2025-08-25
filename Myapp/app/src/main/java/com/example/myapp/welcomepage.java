package com.example.myapp;
// Import necessary Android classes
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class welcomepage extends AppCompatActivity {
   //Creating Variables...
    CheckBox agreeCheckBox;
    Button continueButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Call parent constructor
        super.onCreate(savedInstanceState);
        // Enable full-screen edge-to-edge layout
        EdgeToEdge.enable(this);
        // Set the layout for this activity
        setContentView(R.layout.activity_welcomepage);

        // Initialize Views
        agreeCheckBox = findViewById(R.id.checkBox1);
        continueButton = findViewById(R.id.customButton);


        // Handle Button Click
        continueButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Check if the checkbox is checked
                if (agreeCheckBox.isChecked()) {
                    // If checkbox is ticked, go to login page
                    Intent intent = new Intent(welcomepage.this,logintypes.class); // Use your Login activity
                    startActivity(intent);
                } else {
                    // If checkbox is not ticked, show message
                    Toast.makeText(welcomepage.this, "Please agree to continue", Toast.LENGTH_SHORT).show();
                }
            }

        });
    }
}