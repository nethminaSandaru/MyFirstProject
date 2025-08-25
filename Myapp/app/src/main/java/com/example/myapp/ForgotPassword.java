package com.example.myapp;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPassword extends AppCompatActivity {

    private TextInputEditText emailInput, newPasswordInput;
    private Button resetPasswordButton;
    private TextView errorMessage;
    private ImageView loadingGif;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_forgot_password);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Initialize views
        emailInput = findViewById(R.id.emailInput);
        newPasswordInput = findViewById(R.id.newPasswordInput);
        resetPasswordButton = findViewById(R.id.resetPasswordButton);
        errorMessage = findViewById(R.id.errorMessage);
        loadingGif = findViewById(R.id.loadingGif);

        resetPasswordButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String newPassword = newPasswordInput.getText().toString().trim();

            if (validateInputs(email, newPassword)) {
                showLoading(true);
                mAuth.sendPasswordResetEmail(email)
                        .addOnSuccessListener(aVoid -> {
                            updatePassword(email, newPassword);
                            showLoading(false);
                        })
                        .addOnFailureListener(e -> {
                            errorMessage.setText("Error: " + e.getMessage());
                            showLoading(false);
                        });
            }
        });
    }

    private boolean validateInputs(String email, String password) {
        errorMessage.setText("");
        if (TextUtils.isEmpty(email)) {
            errorMessage.setText("Please enter your email");
            return false;
        }
        if (TextUtils.isEmpty(password)) {
            errorMessage.setText("Please enter a new password");
            return false;
        }
        if (password.length() != 6 || !password.matches("^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@#$%^&+=!]).*$")) {
            errorMessage.setText("Password must be 6 characters with uppercase, lowercase, number, and special character");
            return false;
        }
        return true;
    }

    private void updatePassword(String email, String newPassword) {
        mAuth.getCurrentUser().updatePassword(newPassword)
                .addOnSuccessListener(aVoid -> {
                    errorMessage.setText("Password updated successfully");
                })
                .addOnFailureListener(e -> {
                    errorMessage.setText("Failed to update password: " + e.getMessage());
                });
    }

    private void showLoading(boolean show) {
        loadingGif.setVisibility(show ? View.VISIBLE : View.GONE);
        resetPasswordButton.setEnabled(!show);
    }
}