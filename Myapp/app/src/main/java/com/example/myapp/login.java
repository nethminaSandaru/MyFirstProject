package com.example.myapp;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class login extends AppCompatActivity {

    EditText usernameBox, passwordBox;
    Button loginBtn;
    CheckBox showPasswordBox;
    TextView forgetText, signupText;
    ImageView fbLogin, instaLogin;

    FirebaseAuth mAuth;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize Firebase Authentication
        mAuth = FirebaseAuth.getInstance();

        // Bind views
        usernameBox = findViewById(R.id.uname);
        passwordBox = findViewById(R.id.pword);
        loginBtn = findViewById(R.id.logbtn);
        showPasswordBox = findViewById(R.id.checkBox2);
        forgetText = findViewById(R.id.forgettextview);
        signupText = findViewById(R.id.signup);
        fbLogin = findViewById(R.id.fbimg);
        instaLogin = findViewById(R.id.instaimg);

        // Show or hide password
        showPasswordBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                passwordBox.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                passwordBox.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        });

        // Login logic
        loginBtn.setOnClickListener(v -> {
            String email = usernameBox.getText().toString().trim();
            String password = passwordBox.getText().toString().trim();

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Firebase Authentication login
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            FirebaseUser user = mAuth.getCurrentUser();
                            Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                            startActivity(new Intent(this,home.class));
                            finish();
                        } else {
                            Toast.makeText(this, "Wrong username or password!", Toast.LENGTH_SHORT).show();
                        }
                    });
        });

        // Redirect to sign-up page
        signupText.setOnClickListener(v -> {
            startActivity(new Intent(this, register.class));
        });

        // Redirect to forgot password page
        forgetText.setOnClickListener(v -> {
            startActivity(new Intent(this, ForgotPassword.class));
        });

        // Placeholder for Facebook login
        fbLogin.setOnClickListener(v -> {
            Toast.makeText(this, "Facebook login clicked", Toast.LENGTH_SHORT).show();

        });

        // Placeholder for Instagram login
        instaLogin.setOnClickListener(v -> {
            Toast.makeText(this, "Instagram login clicked", Toast.LENGTH_SHORT).show();

        });
    }
}
