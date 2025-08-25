package com.example.myapp;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrainSeatsBooking extends AppCompatActivity {

    private static final int STORAGE_PERMISSION_CODE = 1;
    private ViewPager2 viewPager;
    private EditText name, email, nic, date, phone;
    private Spinner numberOfSeats, to, from, trainType, trainClass, seatsNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_train_seats_booking);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Request storage permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, STORAGE_PERMISSION_CODE);
        }

        // Find views
        TextView title = findViewById(R.id.title);
        viewPager = findViewById(R.id.viewpager);
        name = findViewById(R.id.name);
        email = findViewById(R.id.email);
        nic = findViewById(R.id.nic);
        numberOfSeats = findViewById(R.id.number_of_seats);
        to = findViewById(R.id.to);
        from = findViewById(R.id.from);
        trainType = findViewById(R.id.train_type);
        trainClass = findViewById(R.id.train_class);
        seatsNumber = findViewById(R.id.seats_number);
        date = findViewById(R.id.date);
        phone = findViewById(R.id.phone);
        Button bookButton = findViewById(R.id.book_button);
        Button backButton = findViewById(R.id.back_button);

        // Set current date as default (August 11, 2025, 05:12 AM +0530)
        Calendar calendar = Calendar.getInstance();
        calendar.set(2025, Calendar.AUGUST, 11, 5, 12); // Set to 05:12 AM
        date.setText(calendar.get(Calendar.DAY_OF_MONTH) + "-" + (calendar.get(Calendar.MONTH) + 1) + "-" + calendar.get(Calendar.YEAR));

        // Setup ViewPager2 for GIF slideshow with verified train GIFs
        List<String> images = Arrays.asList(
                "https://media.giphy.com/media/3o7TKTDnH2kQ2V6XIo/giphy.gif", // Train moving
                "https://media.giphy.com/media/l0HlRnAWXxn0vpf6E/giphy.gif", // Train animation
                "https://media.giphy.com/media/26n6yK9wQb8Qe5o4k/giphy.gif"  // Train journey
        );
        ImageAdapter imageAdapter = new ImageAdapter(this, images);
        viewPager.setAdapter(imageAdapter);

        // Auto slide
        final Handler handler = new Handler();
        final Runnable runnable = new Runnable() {
            int currentPosition = 0;
            @Override
            public void run() {
                currentPosition = viewPager.getCurrentItem();
                currentPosition = (currentPosition + 1) % images.size();
                viewPager.setCurrentItem(currentPosition, true);
                handler.postDelayed(this, 3000);
            }
        };
        handler.postDelayed(runnable, 3000);

        // Setup spinners
        List<String> numSeatsList = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            numSeatsList.add(String.valueOf(i));
        }
        ArrayAdapter<String> numSeatsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, numSeatsList);
        numSeatsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        numberOfSeats.setAdapter(numSeatsAdapter);
        numberOfSeats.setSelection(0); // Default to "1"

        String[] stations = getResources().getStringArray(R.array.stations_array);
        ArrayAdapter<String> stationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, stations);
        stationAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        to.setAdapter(stationAdapter);
        from.setAdapter(stationAdapter);

        List<String> trainTypes = Arrays.asList("Express", "Local", "Intercity");
        ArrayAdapter<String> trainTypeAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, trainTypes);
        trainTypeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        trainType.setAdapter(trainTypeAdapter);

        String[] classList = getResources().getStringArray(R.array.classes_array);
        ArrayAdapter<String> classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        trainClass.setAdapter(classAdapter);

        List<String> seatsList = Arrays.asList("A1", "A2", "B1", "B2", "C1", "C2");
        ArrayAdapter<String> seatsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, seatsList);
        seatsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        seatsNumber.setAdapter(seatsAdapter);

        // Date picker on click
        date.setOnClickListener(v -> {
            Calendar cal = Calendar.getInstance();
            int year = cal.get(Calendar.YEAR);
            int month = cal.get(Calendar.MONTH);
            int day = cal.get(Calendar.DAY_OF_MONTH);
            DatePickerDialog datePickerDialog = new DatePickerDialog(TrainSeatsBooking.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        date.setText(selectedDay + "-" + (selectedMonth + 1) + "-" + selectedYear);
                    }, year, month, day);
            datePickerDialog.show();
        });

        // Book button click
        bookButton.setOnClickListener(v -> {
            String nameStr = name.getText().toString().trim();
            String emailStr = email.getText().toString().trim();
            String nicStr = nic.getText().toString().trim();
            String dateStr = date.getText().toString().trim();
            String phoneStr = phone.getText().toString().trim();

            if (TextUtils.isEmpty(nameStr) || TextUtils.isEmpty(emailStr) || TextUtils.isEmpty(nicStr) ||
                    TextUtils.isEmpty(dateStr) || TextUtils.isEmpty(phoneStr)) {
                Toast.makeText(TrainSeatsBooking.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            Map<String, Object> booking = new HashMap<>();
            booking.put("name", nameStr);
            booking.put("Email", emailStr);
            booking.put("NIC", nicStr);
            booking.put("NumberOfSeats", numberOfSeats.getSelectedItem().toString());
            booking.put("Date", dateStr);
            booking.put("From", from.getSelectedItem().toString());
            booking.put("To", to.getSelectedItem().toString());
            booking.put("TrainName", trainType.getSelectedItem().toString());
            booking.put("phone", phoneStr);
            booking.put("Class", trainClass.getSelectedItem().toString());
            booking.put("SeatsNumber", seatsNumber.getSelectedItem().toString());

            FirebaseFirestore db = FirebaseFirestore.getInstance();
            db.collection("Booking")
                    .add(booking)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(TrainSeatsBooking.this, "Booking successful!", Toast.LENGTH_SHORT).show();
                        generatePdf(booking);
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(TrainSeatsBooking.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    });
        });

        // Back button click
        backButton.setOnClickListener(v -> finish());
    }

    private void generatePdf(Map<String, Object> data) {
        PdfDocument pdfDocument = new PdfDocument();
        Paint paint = new Paint();
        PdfDocument.PageInfo pageInfo = new PdfDocument.PageInfo.Builder(595, 842, 1).create(); // A4 size
        PdfDocument.Page page = pdfDocument.startPage(pageInfo);
        Canvas canvas = page.getCanvas();

        int y = 25;
        canvas.drawText("Train Booking Details", 10, y, paint);
        y += 30;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            canvas.drawText(entry.getKey() + ": " + entry.getValue().toString(), 10, y, paint);
            y += 20;
        }

        pdfDocument.finishPage(page);

        try {
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            File file = new File(downloadsDir, "train_booking_" + new Date().getTime() + ".pdf");
            FileOutputStream fos = new FileOutputStream(file);
            pdfDocument.writeTo(fos);
            pdfDocument.close();
            fos.close();
            Toast.makeText(this, "PDF saved to Downloads folder", Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error saving PDF: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public class ImageAdapter extends RecyclerView.Adapter<ImageAdapter.ViewHolder> {
        private Context context;
        private List<String> images;

        public ImageAdapter(Context ctx, List<String> imgs) {
            context = ctx;
            images = imgs;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            ImageView imageView = new ImageView(context);
            imageView.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT));
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            return new ViewHolder(imageView);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String url = images.get(position);
            RequestOptions options = new RequestOptions()
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .error(R.drawable.ic_launcher_background) // Fallback image
                    .placeholder(R.drawable.ic_launcher_background); // Placeholder while loading
            Glide.with(context)
                    .asGif()
                    .load(url)
                    .apply(options)
                    .into(holder.imageView);
        }

        @Override
        public int getItemCount() {
            return images.size();
        }

        public class ViewHolder extends RecyclerView.ViewHolder {
            ImageView imageView;

            public ViewHolder(@NonNull ImageView itemView) {
                super(itemView);
                imageView = itemView;
            }
        }
    }
}