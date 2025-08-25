package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class home extends AppCompatActivity {

    private Button bookingBtn, buyTicketBtn, viewAlertBtn, viewScheduleBtn;
    private TextView booking;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        bookingBtn = findViewById(R.id.bookingbtn);
        buyTicketBtn = findViewById(R.id.buybtn);
        viewAlertBtn = findViewById(R.id.alertbtn);
        viewScheduleBtn = findViewById(R.id.viewschedulebtn);


        bookingBtn.setOnClickListener(v -> startActivity(new Intent(home.this,TrainSeatsBooking.class)));
        buyTicketBtn.setOnClickListener(v -> startActivity(new Intent(home.this, buy.class)));
        viewAlertBtn.setOnClickListener(v -> startActivity(new Intent(home.this, viewalert.class)));
        viewScheduleBtn.setOnClickListener(v -> startActivity(new Intent(home.this, viewtrainschedule.class)));

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setSelectedItemId(R.id.home);

        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home) {
                startActivity(new Intent(home.this, passengerdashbord.class));
                return true;
            } else if (itemId == R.id.search) {
                startActivity(new Intent(home.this, search.class));
                return true;
            } else if (itemId == R.id.call) {
                startActivity(new Intent(home.this, contactus.class));
                return true;
            }
            return false;
        });
    }
}
