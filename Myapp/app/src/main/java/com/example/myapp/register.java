package com.example.myapp;

import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.util.HashMap;
import java.util.UUID;

public class register extends AppCompatActivity {

    private EditText nameInput, emailInput, phoneInput, passwordInput;
    private Button signupBtn, choosePhotoBtn;
    private ImageView profileImageView;
    private Uri imageUri;
    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;
    private StorageReference storageReference;
    private ProgressDialog progressDialog;

    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // Firebase
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        storageReference = FirebaseStorage.getInstance().getReference("ProfilePhotos");

        // UI elements
        nameInput = findViewById(R.id.uname);
        emailInput = findViewById(R.id.uemail);
        phoneInput = findViewById(R.id.uphone);
        passwordInput = findViewById(R.id.upword);
        profileImageView = findViewById(R.id.imageProfile);
        choosePhotoBtn = findViewById(R.id.btnChoosePhoto);
        signupBtn = findViewById(R.id.signupbtn);

        progressDialog = new ProgressDialog(this);
        progressDialog.setMessage("Registering...");

        // Image picker
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        imageUri = result.getData().getData();
                        profileImageView.setImageURI(imageUri);
                    }
                });

        choosePhotoBtn.setOnClickListener(view -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        signupBtn.setOnClickListener(view -> registerPassenger());

        TextView loginText = findViewById(R.id.choselogbtn);
        loginText.setOnClickListener(view -> {
            startActivity(new Intent(register.this, login.class));
            finish();
        });
    }

    private void registerPassenger() {
        String name = nameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email format");
            return;
        }

        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            return;
        }

        progressDialog.show();

        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                String uid = mAuth.getCurrentUser().getUid();

                if (imageUri != null) {
                    // Upload image if selected
                    uploadImageAndSaveData(uid, name, email, phone, password);
                } else {
                    // Save data without image
                    savePassengerData(uid, name, email, phone, password, "");
                }

            } else {
                progressDialog.dismiss();
                if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                    Toast.makeText(this, "Email already in use.", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Registration failed: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                }
            }
        });
    }

    private void uploadImageAndSaveData(String uid, String name, String email, String phone, String password) {
        StorageReference fileRef = storageReference.child(UUID.randomUUID().toString());

        fileRef.putFile(imageUri).addOnSuccessListener(taskSnapshot ->
                fileRef.getDownloadUrl().addOnSuccessListener(uri -> {
                    savePassengerData(uid, name, email, phone, password, uri.toString());
                })
        ).addOnFailureListener(e -> {
            progressDialog.dismiss();
            Toast.makeText(this, "Image upload failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        });
    }

    private void savePassengerData(String uid, String name, String email, String phone, String password, String profilePhotoUrl) {
        DocumentReference docRef = firestore.collection("Passenger").document(uid);
        HashMap<String, Object> userMap = new HashMap<>();
        userMap.put("name", name);
        userMap.put("email", email);
        userMap.put("phone", phone);
        userMap.put("Password", password);
        userMap.put("profilephoto", profilePhotoUrl);

        docRef.set(userMap).addOnCompleteListener(task -> {
            progressDialog.dismiss();
            if (task.isSuccessful()) {
                Toast.makeText(register.this, "Registration successful!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(register.this, login.class));
                finish();
            } else {
                Toast.makeText(register.this, "Failed to save user data", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
