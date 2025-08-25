package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class Adminlogin extends AppCompatActivity {

    private EditText emailEt, passwordEt;
    private CheckBox showPasswordCb;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adminlogin);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Find views
        emailEt = findViewById(R.id.email_et);
        passwordEt = findViewById(R.id.password_et);
        showPasswordCb = findViewById(R.id.show_password_cb);
        Button backBtn = findViewById(R.id.back_btn);
        Button loginBtn = findViewById(R.id.login_btn);

        // Set default values
        emailEt.setText("");
        passwordEt.setText("");

        // Show/Hide password checkbox listener
        showPasswordCb.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                passwordEt.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
            } else {
                passwordEt.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
            passwordEt.setSelection(passwordEt.getText().length());
        });

        // Back button listener
        backBtn.setOnClickListener(v -> {
            Intent intent = new Intent(Adminlogin.this, logintypes.class);
            startActivity(intent);
            finish();
        });

        // Login button listener
        loginBtn.setOnClickListener(v -> {
            String email = emailEt.getText().toString().trim();
            String password = passwordEt.getText().toString().trim();

            if (email.equals("admin1@gmail.com") && password.equals("admin@1")) {
                Intent intent = new Intent(Adminlogin.this, adminhome.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(Adminlogin.this, "Invalid email or password", Toast.LENGTH_SHORT).show();
            }
        });
    }
}