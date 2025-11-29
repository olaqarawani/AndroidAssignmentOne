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

    private String mode;           // "add" or "edit"
    private String editingTripId;  // ID of trip when editing

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_trip);

        // ===== Bind Views =====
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

        // ===== Determine mode (add or edit) =====
        mode = getIntent().getStringExtra("mode");
        if (mode == null) mode = "add";

        if (mode.equals("edit")) {
            editingTripId = getIntent().getStringExtra("trip_id");
            loadTripAndFillForm();
        }

        // ===== Date Picker =====
        btnPickDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showDatePicker();
            }
        });

        // ===== Save button =====
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveTrip();
                finish();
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

    // ===== Save Trip =====
    private void saveTrip() {
        String title = edtTitle.getText().toString().trim();
        String dest = edtDestination.getText().toString().trim();
        String date = txtDate.getText().toString().trim();

        // get type from selected radio button
        String type = "";
        if (rbfamily.isChecked()) type = "Family/Personal";
        else if (rbschool.isChecked()) type = "School";
        else type = "Business";

        boolean needHotel = cbNeedHotel.isChecked();
        boolean notificationsOn = swNotifications.isChecked();

        List<Trip> trips = loadAllTrips();

        if (mode.equals("add")) {
            String id = UUID.randomUUID().toString();
            Trip t = new Trip(id, title, dest, date, type, needHotel, notificationsOn);
            trips.add(t);
        }
        else if (mode.equals("edit") && editingTripId != null) {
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
        }

        MainActivity.saveTripsToPrefs(this, trips);
    }

    // ===== Load Data into Form when Editing =====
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

                break;
            }
        }
    }

    // ===== Load all Trips from SharedPreferences =====
    private List<Trip> loadAllTrips() {
        List<Trip> list = new ArrayList<>();

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(MainActivity.KEY_TRIPS, new HashSet<String>());

        for (String s : set) {
            // Format: id|title|destination|date|type|needHotel|notificationsOn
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
