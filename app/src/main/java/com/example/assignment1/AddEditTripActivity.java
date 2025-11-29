package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class AddEditTripActivity extends AppCompatActivity {

    private EditText edtTitle, edtDestination;
    private TextView txtDate;
    private Button btnPickDate, btnSave;
    private RadioGroup rgType;
    private RadioButton rbfamily, rbschool, rbBusiness;
    private CheckBox cbNeedHotel;
    private Switch swNotifications;

    private String mode;
    private String editingTripId;

    private String origTitle, origDest, origDate, origType;
    private boolean origNeedHotel, origNotificationsOn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_trip);

        edtTitle = findViewById(R.id.edtTitle);
        edtDestination = findViewById(R.id.edtDestination);
        txtDate = findViewById(R.id.txtDate);
        btnPickDate = findViewById(R.id.btnPickDate);
        btnSave = findViewById(R.id.btnSaveTrip);
        rgType = findViewById(R.id.rgType);

        rbfamily = findViewById(R.id.rbfamily);
        rbschool = findViewById(R.id.rbschool);
        rbBusiness = findViewById(R.id.rbBusiness);

        cbNeedHotel = findViewById(R.id.cbNeedHotel);
        swNotifications = findViewById(R.id.swNotifications);

        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "add";

        if (mode.equals("edit")) {
            editingTripId = getIntent().getStringExtra("trip_id");
            loadTripAndFillForm();
        }

        btnPickDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTrip();
            }
        });
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int y, int m, int d) {
                        String dateStr = d + "/" + (m + 1) + "/" + y;
                        txtDate.setText(dateStr);
                    }
                },
                year, month, day
        );
        dialog.show();
    }

    private void saveTrip() {
        String title = edtTitle.getText().toString().trim();
        String dest = edtDestination.getText().toString().trim();
        String date = txtDate.getText().toString().trim();

        if (title.equals("")) {
            Toast.makeText(this, "Please enter a trip title", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dest.equals("")) {
            Toast.makeText(this, "Please enter a destination", Toast.LENGTH_SHORT).show();
            return;
        }

        if (date.equals("") || date.equals("No date selected")) {
            Toast.makeText(this, "Please pick a date", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!rbfamily.isChecked() && !rbschool.isChecked() && !rbBusiness.isChecked()) {
            Toast.makeText(this, "Please choose a trip type", Toast.LENGTH_SHORT).show();
            return;
        }

        String type;
        if (rbfamily.isChecked()) {
            type = "Family/Personal";
        } else if (rbschool.isChecked()) {
            type = "School";
        } else {
            type = "Business";
        }

        boolean needHotel = cbNeedHotel.isChecked();
        boolean notificationsOn = swNotifications.isChecked();

        List<Trip> trips = loadAllTrips();

        if (mode.equals("add")) {
            String id = UUID.randomUUID().toString();
            Trip t = new Trip(id, title, dest, date, type, needHotel, notificationsOn);
            trips.add(t);
            MainActivity.saveTripsToPrefs(this, trips);
            Toast.makeText(this, "Trip added successfully", Toast.LENGTH_SHORT).show();
        } else if (mode.equals("edit") && editingTripId != null) {

            boolean changed = false;

            if (!title.equals(origTitle)) changed = true;
            if (!dest.equals(origDest)) changed = true;
            if (!date.equals(origDate)) changed = true;
            if (!type.equals(origType)) changed = true;
            if (needHotel != origNeedHotel) changed = true;
            if (notificationsOn != origNotificationsOn) changed = true;

            if (!changed) {
                finish();
                return;
            }

            for (Trip t : trips) {
                if (t.id.equals(editingTripId)) {
                    t.title = title;
                    t.destination = dest;
                    t.date = date;
                    t.type = type;
                    t.needHotel = needHotel;
                    t.notificationsOn = notificationsOn;
                    break;
                }
            }
            MainActivity.saveTripsToPrefs(this, trips);
            Toast.makeText(this, "Trip updated successfully", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void loadTripAndFillForm() {
        List<Trip> trips = loadAllTrips();
        for (Trip t : trips) {
            if (t.id.equals(editingTripId)) {

                edtTitle.setText(t.title);
                edtDestination.setText(t.destination);
                txtDate.setText(t.date);

                if (t.type.equals("Family/Personal")) {
                    rbfamily.setChecked(true);
                } else if (t.type.equals("School")) {
                    rbschool.setChecked(true);
                } else {
                    rbBusiness.setChecked(true);
                }

                cbNeedHotel.setChecked(t.needHotel);
                swNotifications.setChecked(t.notificationsOn);

                origTitle = t.title;
                origDest = t.destination;
                origDate = t.date;
                origType = t.type;
                origNeedHotel = t.needHotel;
                origNotificationsOn = t.notificationsOn;

                break;
            }
        }
    }

    private List<Trip> loadAllTrips() {
        List<Trip> list = new ArrayList<>();

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(MainActivity.KEY_TRIPS, new HashSet<String>());

        for (String s : set) {
            String[] p = s.split("\\|");
            if (p.length == 7) {
                list.add(new Trip(
                        p[0], p[1], p[2], p[3], p[4],
                        Boolean.parseBoolean(p[5]),
                        Boolean.parseBoolean(p[6])
                ));
            }
        }

        return list;
    }
}
