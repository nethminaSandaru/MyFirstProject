package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class Privacy extends AppCompatActivity {

    private FirebaseAuth auth;
    private FirebaseUser user; // Declare user as a class field
    private TextView emailText;
    private EditText newPasswordInput;
    private CheckBox showPasswordCheckbox;
    private Button changePasswordBtn, backBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_privacy);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Auth
        auth = FirebaseAuth.getInstance();

        // Initialize UI components
        emailText = findViewById(R.id.email_text);
        newPasswordInput = findViewById(R.id.new_password_input);
        showPasswordCheckbox = findViewById(R.id.show_password_checkbox);
        changePasswordBtn = findViewById(R.id.change_password_btn);
        backBtn = findViewById(R.id.back_btn);

        // Load current user's email
        user = auth.getCurrentUser();
        if (user != null) {
            emailText.setText(user.getEmail());
        } else {
            Toast.makeText(this, "No user logged in", Toast.LENGTH_SHORT).show();
            finish();
        }

        // Toggle password visibility
        showPasswordCheckbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                newPasswordInput.setTransformationMethod(null); // Show password
            } else {
                newPasswordInput.setTransformationMethod(new PasswordTransformationMethod()); // Hide password
            }
            newPasswordInput.setSelection(newPasswordInput.getText().length()); // Move cursor to end
        });

        // Change password button click listener
        changePasswordBtn.setOnClickListener(v -> {
            String newPassword = newPasswordInput.getText().toString().trim();
            if (newPassword.isEmpty()) {
                newPasswordInput.setError("Please enter a new password");
                return;
            }
            if (newPassword.length() < 6) {
                newPasswordInput.setError("Password must be at least 6 characters");
                return;
            }

            if (user != null) {
                user.updatePassword(newPassword)
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful()) {
                                Toast.makeText(Privacy.this, "Password updated successfully", Toast.LENGTH_SHORT).show();
                                newPasswordInput.setText(""); // Clear input
                            } else {
                                Toast.makeText(Privacy.this, "Failed to update password: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
            }
        });

        // Back button click listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Privacy.this, passengerdashbord.class);
            startActivity(intent);
            finish();
        });
    }
}