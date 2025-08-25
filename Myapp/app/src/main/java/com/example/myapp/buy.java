package com.example.myapp;

import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Date;

public class buy extends AppCompatActivity {

    private EditText etName, etNIC, etEmail;
    private Spinner spinnerFrom, spinnerTo, spinnerClass;
    private Button btnBuyTicket, btnBack;

    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_buy);

        // Initialize Firebase (make sure google-services.json is added)
        FirebaseApp.initializeApp(this);
        db = FirebaseFirestore.getInstance();

        etName = findViewById(R.id.etName);
        etNIC = findViewById(R.id.etNIC);
        etEmail = findViewById(R.id.etEmail);

        spinnerFrom = findViewById(R.id.spinnerFrom);
        spinnerTo = findViewById(R.id.spinnerTo);
        spinnerClass = findViewById(R.id.spinnerClass);

        btnBuyTicket = findViewById(R.id.btnBuyTicket);
        btnBack = findViewById(R.id.btnBack);

        // Populate spinners from arrays.xml
        String[] stations = getResources().getStringArray(R.array.stations_array);
        String[] classes = getResources().getStringArray(R.array.classes_array);

        ArrayAdapter<String> stationAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, stations);
        stationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, classes);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinnerFrom.setAdapter(stationAdapter);
        spinnerTo.setAdapter(stationAdapter);
        spinnerClass.setAdapter(classAdapter);

        btnBack.setOnClickListener(v -> finish());

        btnBuyTicket.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String nic = etNIC.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String from = spinnerFrom.getSelectedItem() != null ? spinnerFrom.getSelectedItem().toString() : "";
            String to = spinnerTo.getSelectedItem() != null ? spinnerTo.getSelectedItem().toString() : "";
            String cls = spinnerClass.getSelectedItem() != null ? spinnerClass.getSelectedItem().toString() : "";

            if (name.isEmpty() || nic.isEmpty() || email.isEmpty()) {
                Toast.makeText(buy.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            // Build map to save
            Map<String, Object> data = new HashMap<>();
            data.put("Name", name);
            data.put("NIC", nic);
            data.put("Email", email);
            data.put("From", from);
            data.put("To", to);
            data.put("Class", cls);
            data.put("Timestamp", new Date());

            // Save to Firestore collection "buy"
            db.collection("buy")
                    .add(data)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(buy.this, "Purchase saved", Toast.LENGTH_SHORT).show();
                        // create pdf using saved data (include doc id)
                        createPdfAndSave(data, documentReference.getId());
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(buy.this, "Failed to save: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void createPdfAndSave(Map<String, Object> ticketData, String docId) {
        // Create a simple A4 style pdf with the ticket contents
        PdfDocument pdfDocument = new PdfDocument();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4-ish in points
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();
        Paint paint = new Paint();
        paint.setTextSize(14);

        int x = 20;
        int y = 40;

        canvas.drawText("Train Ticket", x, y, paint);
        y += 30;

        // print each field
        for (Map.Entry<String, Object> entry : ticketData.entrySet()) {
            String line = entry.getKey() + " : " + String.valueOf(entry.getValue());
            canvas.drawText(line, x, y, paint);
            y += 22;
        }

        y += 10;
        canvas.drawText("Document ID: " + docId, x, y, paint);

        pdfDocument.finishPage(page);

        // Save directly to public Downloads folder
        File downloadsFolder = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        if (!downloadsFolder.exists()) downloadsFolder.mkdirs();

        String fileName = "ticket_" + System.currentTimeMillis() + ".pdf";
        File file = new File(downloadsFolder, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            pdfDocument.writeTo(fos);
            Toast.makeText(this, "PDF saved in Downloads: " + file.getAbsolutePath(), Toast.LENGTH_LONG).show();

            // Open PDF using FileProvider
            Uri pdfUri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".provider",
                    file
            );

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(pdfUri, "application/pdf");
            intent.setFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NO_HISTORY);

            try {
                startActivity(intent);
            } catch (Exception ex) {
                // If open fails, show share sheet
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("application/pdf");
                share.putExtra(Intent.EXTRA_STREAM, pdfUri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(share, "Share PDF"));
            }

        } catch (IOException e) {
            Toast.makeText(this, "Error saving PDF: " + e.getMessage(), Toast.LENGTH_LONG).show();
            e.printStackTrace();
        } finally {
            pdfDocument.close();
        }
    }
}