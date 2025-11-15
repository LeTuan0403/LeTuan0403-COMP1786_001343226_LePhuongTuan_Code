package com.example.m_hike;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import java.util.Date;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;

public class ObservationActivity extends AppCompatActivity {

    private static final String TAG = "ObservationActivity";
    DatabaseHelper db;
    AutoCompleteTextView hikeAutoCompleteTextView; // Input for selecting hike
    EditText etObservation, etComment, etObservationTime; // Input fields
    Button btnSave, btnViewObs; // Action buttons
    MaterialToolbar toolbar; // Toolbar

    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()); // Date format
    HashMap<String, Integer> hikeIdMap; // Map hike name -> ID
    ArrayList<String> hikeNames; // List of hike names
    int preselectedHikeId = -1; // Optional pre-selected hike ID

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_observation);

        db = new DatabaseHelper(this); // Initialize database helper
        toolbar = findViewById(R.id.toolbar); // Bind toolbar
        hikeAutoCompleteTextView = findViewById(R.id.hikeAutoCompleteTextView); // Bind AutoCompleteTextView
        etObservation = findViewById(R.id.etObservation); // Bind observation input
        etComment = findViewById(R.id.etComment); // Bind comment input
        etObservationTime = findViewById(R.id.etObservationTime); // Bind observation time input
        btnSave = findViewById(R.id.btnSaveObs); // Bind save button
        btnViewObs = findViewById(R.id.btnViewObs); // Bind view observations button

        toolbar.setNavigationOnClickListener(v -> finish()); // Back button finishes activity
        preselectedHikeId = getIntent().getIntExtra("HIKE_ID", -1); // Get pre-selected hike ID from intent

        loadHikeNames(); // Load hike names from database

        etObservationTime.setOnClickListener(v -> showDateTimePicker()); // Open date & time picker
        setDefaultObservationTime(); // Set default current time
        btnSave.setOnClickListener(v -> saveObservation()); // Save observation
        btnViewObs.setOnClickListener(v -> { // Open view observations activity
            Intent intent = new Intent(this, ViewObservationsActivity.class);
            startActivity(intent);
        });
    }

    private void loadHikeNames() {
        hikeIdMap = new HashMap<>(); // Initialize map
        hikeNames = new ArrayList<>(); // Initialize list
        String preselectedHikeName = null; // Pre-selected hike name if exists

        Log.d(TAG, "Loading hike names...");

        try (Cursor c = db.getAllHikeNames()) { // Load hike IDs and names from database
            if (c != null && c.moveToFirst()) {
                do {
                    int id = c.getInt(c.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String name = c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));

                    hikeIdMap.put(name, id); // Map name -> ID
                    hikeNames.add(name); // Add to list
                    if (id == preselectedHikeId) {
                        preselectedHikeName = name; // Remember pre-selected name
                    }

                } while (c.moveToNext());
            } else {
                Log.d(TAG, "No hikes found in database."); // Log if none found
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading hike names: " + e.getMessage(), e); // Log errors
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_dropdown_item_1line, hikeNames); // Adapter for AutoCompleteTextView
        hikeAutoCompleteTextView.setAdapter(adapter);

        if (preselectedHikeName != null) { // Set pre-selected hike if any
            hikeAutoCompleteTextView.setText(preselectedHikeName, false);
            Log.d(TAG, "Pre-selected hike: " + preselectedHikeName);
        }
    }

    private void saveObservation() {
        String observation = etObservation.getText().toString().trim(); // Get observation text
        String time = etObservationTime.getText().toString().trim(); // Get observation time

        if (observation.isEmpty()) { // Validate observation
            Toast.makeText(this, "Observation is required", Toast.LENGTH_SHORT).show();
            return;
        }
        if (time.isEmpty()) { // Validate time
            Toast.makeText(this, "Observation Time is required", Toast.LENGTH_SHORT).show();
            return;
        }

        String hikeName = hikeAutoCompleteTextView.getText().toString(); // Get selected hike name
        Integer hikeId = hikeIdMap.get(hikeName); // Map to hike ID

        if (hikeId == null) { // Validate hike selection
            Toast.makeText(this, "Please select a valid hike from the list", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues cv = new ContentValues(); // Prepare values to save
        cv.put("HikeID", hikeId);
        cv.put("Observation", observation);
        cv.put("Time", time);
        cv.put("Comment", etComment.getText().toString().trim());

        boolean success = db.insertObservation(cv); // Insert into database

        if (success) { // Notify success
            Toast.makeText(this, "Observation saved successfully", Toast.LENGTH_SHORT).show();
            etObservation.setText(""); // Clear observation field
            etComment.setText(""); // Clear comment field
            setDefaultObservationTime(); // Reset time to current
        } else {
            Toast.makeText(this, "Error saving observation", Toast.LENGTH_SHORT).show(); // Notify failure
        }
    }

    private void setDefaultObservationTime() {
        etObservationTime.setText(sdf.format(new Date())); // Set EditText to current datetime
    }

    private void showDateTimePicker() {
        Calendar c = Calendar.getInstance();
        // Show date picker first
        new DatePickerDialog(this, (dateView, year, month, day) -> {
            // Show time picker after date selection
            new TimePickerDialog(this, (timeView, hour, minute) -> {
                Calendar selectedTime = Calendar.getInstance();
                selectedTime.set(year, month, day, hour, minute);
                etObservationTime.setText(sdf.format(selectedTime.getTime())); // Set selected datetime
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }
}
