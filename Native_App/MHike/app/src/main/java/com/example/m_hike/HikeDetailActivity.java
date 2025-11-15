package com.example.m_hike;

import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

public class HikeDetailActivity extends AppCompatActivity {

    private static final String TAG = "HikeDetailActivity";

    DatabaseHelper db;
    TextView tvName, tvLocation, tvDate, tvParking, tvLength,
            tvDifficulty, tvDescription, tvTerrain, tvWeather;
    MaterialToolbar toolbar;
    private int hikeId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hike_detail);

        db = new DatabaseHelper(this); // Initialize database helper
        initializeViews(); // Bind all views
        setupToolbar(); // Setup toolbar UI + back button

        // Get hike ID from Intent
        hikeId = getIntent().getIntExtra("HIKE_ID", -1);
        if (hikeId != -1) {
            loadHikeDetails(); // Load hike data if ID is valid
        } else {
            Log.e(TAG, "No HIKE_ID provided in intent");
            Toast.makeText(this, "Error: No hike ID found", Toast.LENGTH_SHORT).show();
            finish(); // Close activity if no ID found
        }
    }

    private void initializeViews() {
        // Link UI components with layout views
        toolbar = findViewById(R.id.toolbarDetail);
        tvName = findViewById(R.id.tvDetailName);
        tvLocation = findViewById(R.id.tvDetailLocation);
        tvDate = findViewById(R.id.tvDetailDate);
        tvParking = findViewById(R.id.tvDetailParking);
        tvLength = findViewById(R.id.tvDetailLength);
        tvDifficulty = findViewById(R.id.tvDetailDifficulty);
        tvDescription = findViewById(R.id.tvDetailDescription);
        tvTerrain = findViewById(R.id.tvDetailTerrain);
        tvWeather = findViewById(R.id.tvDetailWeather);
    }

    private void setupToolbar() {
        toolbar.setTitle("Hike Details"); // Set toolbar title
        toolbar.setNavigationOnClickListener(v -> finish()); // Back button finishes activity
    }

    private void loadHikeDetails() {
        Log.d(TAG, "Loading details for hike ID: " + hikeId);

        // Query database for hike details
        try (Cursor cursor = db.getHikeById(hikeId)) {

            if (cursor != null && cursor.moveToFirst()) {

                // Retrieve all columns from database
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION));
                String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));
                String parking = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PARKING));
                String length = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LENGTH));
                String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DIFFICULTY));
                String description = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION));
                String terrain = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TERRAIN));
                String weather = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_WEATHER));

                // Display hike details in TextViews using string resources
                tvName.setText(getString(R.string.detail_name, name));
                tvLocation.setText(getString(R.string.detail_location, location));
                tvDate.setText(getString(R.string.detail_date, date));
                tvParking.setText(getString(R.string.detail_parking, parking));
                tvLength.setText(getString(R.string.detail_length, length));
                tvDifficulty.setText(getString(R.string.detail_difficulty, difficulty));
                tvTerrain.setText(getString(R.string.detail_terrain, terrain));
                tvWeather.setText(getString(R.string.detail_weather, weather));

                // Handle description visibility (hide if empty)
                if (description != null && !description.isEmpty()) {
                    tvDescription.setText(getString(R.string.detail_description, description));
                    tvDescription.setVisibility(TextView.VISIBLE);
                } else {
                    tvDescription.setVisibility(TextView.GONE); // Hide when no description
                }

            } else {
                Log.w(TAG, "No data found for hike ID: " + hikeId);
                Toast.makeText(this, "Could not load hike details", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            // Log error if database read fails
            Log.e(TAG, "Error loading hike details", e);
            Toast.makeText(this, "Error loading details", Toast.LENGTH_SHORT).show();
        }
    }
}
