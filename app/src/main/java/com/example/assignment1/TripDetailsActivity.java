package com.example.assignment1;


import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.TextView;

public class TripDetailsActivity extends AppCompatActivity {

    private TextView txtDetails;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        txtDetails = findViewById(R.id.txtAllDetails);

        String title = getIntent().getStringExtra("title");
        String dest = getIntent().getStringExtra("destination");
        String date = getIntent().getStringExtra("date");
        String type = getIntent().getStringExtra("type");
        boolean needHotel = getIntent().getBooleanExtra("needHotel", false);
        boolean notifications = getIntent().getBooleanExtra("notificationsOn", false);

        String text = "Title: " + title +
                "\nDestination: " + dest +
                "\nDate: " + date +
                "\nType: " + type +
                "\nNeed Hotel: " + needHotel +
                "\nNotifications: " + notifications;

        txtDetails.setText(text);
    }
}
