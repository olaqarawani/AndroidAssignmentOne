package com.example.assignment1;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends AppCompatActivity implements TripAdapter.OnTripClickListener {

    public static final String PREF_NAME = "trip_prefs";
    public static final String KEY_TRIPS = "trips_list";

    private static final String KEY_SEARCH_TEXT = "search_text";
    private static final String TAG = "LifecycleStep";

    private TripAdapter adapter;
    private EditText edtSearch;

    private final ArrayList<Trip> allTrips = new ArrayList<>();
    private final ArrayList<Trip> filteredTrips = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() state");
        setContentView(R.layout.activity_main);

        RecyclerView recyclerView = findViewById(R.id.recyclerTrips);
        edtSearch = findViewById(R.id.edtSearch);
        Button btnAdd = findViewById(R.id.btnAddTrip);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadTripsFromPrefs();
        filteredTrips.addAll(allTrips);

        adapter = new TripAdapter(filteredTrips, this);
        recyclerView.setAdapter(adapter);

        if (savedInstanceState != null) {
            String searchText = savedInstanceState.getString(KEY_SEARCH_TEXT, "");
            edtSearch.setText(searchText);
            filterTrips(searchText);
        }

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(MainActivity.this, AddEditTripActivity.class);
                i.putExtra("mode", "add");
                startActivity(i);
            }
        });

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterTrips(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterTrips(String query) {
        filteredTrips.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredTrips.addAll(allTrips);
        } else {
            String lower = query.toLowerCase();
            for (Trip t : allTrips) {
                if (t.title.toLowerCase().contains(lower) ||
                        t.destination.toLowerCase().contains(lower)) {
                    filteredTrips.add(t);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }


    private void loadTripsFromPrefs() {
        allTrips.clear();
        SharedPreferences prefs = getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = prefs.getStringSet(KEY_TRIPS, new HashSet<String>());
        for (String s : set) {
            String[] parts = s.split("\\|");
            if (parts.length == 7) {
                Trip t = new Trip(
                        parts[0],
                        parts[1],
                        parts[2],
                        parts[3],
                        parts[4],
                        Boolean.parseBoolean(parts[5]),
                        Boolean.parseBoolean(parts[6])
                );
                allTrips.add(t);
            }
        }
    }

    public static void saveTripsToPrefs(Context context, List<Trip> trips) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        Set<String> set = new HashSet<>();
        for (Trip t : trips) {
            String s = t.id + "|" + t.title + "|" + t.destination + "|" + t.date + "|" +
                    t.type + "|" + t.needHotel + "|" + t.notificationsOn;
            set.add(s);
        }
        prefs.edit().putStringSet(KEY_TRIPS, set).apply();
    }



    @Override
    public void onTripClick(int position) {
        Trip clicked = filteredTrips.get(position);

        Intent intent = new Intent(MainActivity.this, TripDetailsActivity.class);
        intent.putExtra("trip_id", clicked.id);
        intent.putExtra("title", clicked.title);
        intent.putExtra("destination", clicked.destination);
        intent.putExtra("date", clicked.date);
        intent.putExtra("type", clicked.type);
        intent.putExtra("needHotel", clicked.needHotel);
        intent.putExtra("notificationsOn", clicked.notificationsOn);

        startActivity(intent);
    }


    @Override
    public void onTripLongClick(int position) {

        saveTripsToPrefs(this, allTrips);
        filterTrips(edtSearch.getText().toString());
    }


    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() state");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() state");

        loadTripsFromPrefs();
        filterTrips(edtSearch.getText().toString());
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() state");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() state");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() state");
    }



    @Override
    protected void onSaveInstanceState(Bundle outState) {

        outState.putString(KEY_SEARCH_TEXT, edtSearch.getText().toString());
        super.onSaveInstanceState(outState);
    }
}
