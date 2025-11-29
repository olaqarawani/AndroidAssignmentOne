package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import java.util.HashSet;
import java.util.Set;

public class TripDetailsActivity extends AppCompatActivity {

    private TextView txtDetailTitle, txtDetailDestination, txtDetailDate,
            txtDetailType, txtDetailHotel, txtDetailNotifications;

    private Button btnEditTrip;
    private String tripId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_trip_details);

        txtDetailTitle = findViewById(R.id.txtDetailTitle);
        txtDetailDestination = findViewById(R.id.txtDetailDestination);
        txtDetailDate = findViewById(R.id.txtDetailDate);
        txtDetailType = findViewById(R.id.txtDetailType);
        txtDetailHotel = findViewById(R.id.txtDetailHotel);
        txtDetailNotifications = findViewById(R.id.txtDetailNotifications);

        btnEditTrip = findViewById(R.id.btnEditTrip);

        tripId = getIntent().getStringExtra("trip_id");

        String title = getIntent().getStringExtra("title");
        String destination = getIntent().getStringExtra("destination");
        String date = getIntent().getStringExtra("date");
        String type = getIntent().getStringExtra("type");
        boolean needHotel = getIntent().getBooleanExtra("needHotel", false);
        boolean notifications = getIntent().getBooleanExtra("notificationsOn", false);

        setDetailsOnViews(title, destination, date, type, needHotel, notifications);

        btnEditTrip.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (tripId != null) {
                    Intent i = new Intent(TripDetailsActivity.this, AddEditTripActivity.class);
                    i.putExtra("mode", "edit");
                    i.putExtra("trip_id", tripId);
                    startActivity(i);
                }
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshTripFromPrefs();
    }

    private void setDetailsOnViews(String title, String destination, String date,
                                   String type, boolean needHotel, boolean notifications) {
        if (title != null) {
            txtDetailTitle.setText("Title: " + title);
        }
        if (destination != null) {
            txtDetailDestination.setText("Destination: " + destination);
        }
        if (date != null) {
            txtDetailDate.setText("Date: " + date);
        }
        if (type != null) {
            txtDetailType.setText("Type: " + type);
        }
        txtDetailHotel.setText("Book Hotel Room: " + (needHotel ? "Yes" : "No"));
        txtDetailNotifications.setText("Notifications: " + (notifications ? "On" : "Off"));
    }

    private void refreshTripFromPrefs() {
        if (tripId == null) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(MainActivity.KEY_TRIPS, new HashSet<String>());

        for (String s : set) {
            String[] p = s.split("\\|");
            if (p.length == 7) {
                String id = p[0];
                if (id.equals(tripId)) {
                    String title = p[1];
                    String dest = p[2];
                    String date = p[3];
                    String type = p[4];
                    boolean needHotel = Boolean.parseBoolean(p[5]);
                    boolean notifications = Boolean.parseBoolean(p[6]);

                    setDetailsOnViews(title, dest, date, type, needHotel, notifications);
                    break;
                }
            }
        }
    }
}
