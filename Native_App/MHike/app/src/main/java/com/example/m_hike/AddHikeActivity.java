package com.example.m_hike;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog; // Import for alert dialogs
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.appbar.MaterialToolbar;
import java.util.Calendar;
import java.util.Locale;

public class AddHikeActivity extends AppCompatActivity {
    private static final String TAG = "AddHikeActivity";

    private EditText etName, etLocation, etDate, etLength, etDifficulty,
            etDescription, etTerrain, etWeather;
    private SwitchCompat switchParking;
    private Button btnSave;
    private MaterialToolbar toolbar;
    private DatabaseHelper db;
    private int editId = -1;
    private boolean isEditMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_hike);

        initializeViews(); // Initialize all UI components
        setupToolbar(); // Setup toolbar title and back button
        setupListeners(); // Setup click listeners for buttons and fields
        checkEditMode(); // Check if activity is in add or edit mode
    }

    private void initializeViews() {
        db = new DatabaseHelper(this); // Initialize database helper

        // Bind UI elements
        etName = findViewById(R.id.etName);
        etLocation = findViewById(R.id.etLocation);
        etDate = findViewById(R.id.etDate);
        etLength = findViewById(R.id.etLength);
        etDifficulty = findViewById(R.id.etDifficulty);
        etDescription = findViewById(R.id.etDescription);
        etTerrain = findViewById(R.id.etTerrain);
        etWeather = findViewById(R.id.etWeather);
        switchParking = findViewById(R.id.switchParking);
        btnSave = findViewById(R.id.btnSave);
        toolbar = findViewById(R.id.toolbarAdd);
    }

    private void setupToolbar() {
        toolbar.setNavigationOnClickListener(v -> finish()); // Back button finishes activity
        if (isEditMode) {
            toolbar.setTitle(R.string.title_edit_hike); // Set title for edit mode
        } else {
            toolbar.setTitle(R.string.title_add_hike); // Set title for add mode
        }
    }

    private void setupListeners() {
        etDate.setOnClickListener(v -> showDatePicker()); // Open date picker

        btnSave.setOnClickListener(v -> {
            clearErrors(); // Clear previous errors
            if (validateInput()) { // Validate input fields
                showConfirmationDialog(); // Show confirmation before saving
            }
        });
    }

    private void showConfirmationDialog() {
        // Prepare all hike details
        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String date = etDate.getText().toString().trim();
        String parking = switchParking.isChecked() ? getString(R.string.yes) : getString(R.string.no);
        String length = etLength.getText().toString().trim();
        String difficulty = etDifficulty.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String terrain = etTerrain.getText().toString().trim();
        String weather = etWeather.getText().toString().trim();

        // Build confirmation message
        StringBuilder message = new StringBuilder();
        message.append(getString(R.string.detail_name, name)).append("\n\n");
        message.append(getString(R.string.detail_location, location)).append("\n");
        message.append(getString(R.string.detail_date, date)).append("\n");
        message.append(getString(R.string.detail_length, length)).append("\n");
        message.append(getString(R.string.detail_difficulty, difficulty)).append("\n");
        message.append(getString(R.string.detail_parking, parking)).append("\n");
        message.append(getString(R.string.detail_terrain, terrain)).append("\n");
        message.append(getString(R.string.detail_weather, weather));

        if (description != null && !description.isEmpty()) {
            message.append("\n\n").append(getString(R.string.detail_description, description));
        }

        // Show alert dialog to confirm details
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_details_title)
                .setMessage(message.toString())
                .setPositiveButton(R.string.confirm_button, (dialog, which) -> {
                    saveHikeToDatabase(); // Save hike if confirmed
                })
                .setNegativeButton(R.string.edit_button, (dialog, which) -> {
                    dialog.dismiss(); // Allow editing
                })
                .show();
    }

    private void saveHikeToDatabase() {
        ContentValues cv = createContentValues(); // Prepare data
        boolean success;

        if (isEditMode) {
            success = db.updateHike(editId, cv); // Update existing hike
        } else {
            success = db.insertHike(cv); // Insert new hike
        }

        if (success) {
            String message = isEditMode ? "Hike updated successfully" : "Hike added successfully";
            showToast(message);
            setResult(RESULT_OK); // Return success result
            finish(); // Close activity
        } else {
            showToast("Error saving data"); // Show error message
        }
    }

    private void checkEditMode() {
        // Check if activity is opened for editing
        editId = getIntent().getIntExtra("EDIT_ID", -1);
        isEditMode = (editId != -1);

        if (isEditMode) {
            Log.d(TAG, "Edit mode, loading data for ID: " + editId);
            loadHikeData(); // Load existing data for edit
            btnSave.setText(R.string.btn_update_hike);
            toolbar.setTitle(R.string.title_edit_hike);
        } else {
            Log.d(TAG, "Add mode"); // Add new hike
            btnSave.setText(R.string.btn_save_hike);
            toolbar.setTitle(R.string.title_add_hike);
        }
    }

    private void loadHikeData() {
        // Load hike data from database for editing
        try (Cursor c = db.getHikeById(editId)) {
            if (c != null && c.moveToFirst()) {
                etName.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
                etLocation.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION)));
                etDate.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DATE)));
                etLength.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_LENGTH)));
                etDifficulty.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DIFFICULTY)));
                etDescription.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION)));
                etTerrain.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_TERRAIN)));
                etWeather.setText(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_WEATHER)));
                switchParking.setChecked("Yes".equals(c.getString(c.getColumnIndexOrThrow(DatabaseHelper.COL_PARKING))));
            } else {
                showToast("Error loading hike data for editing");
                Log.w(TAG, "No data found for hike ID: " + editId);
                finish();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading hike data", e);
            showToast("Error: " + e.getMessage());
            finish();
        }
    }

    private void showDatePicker() {
        // Show a date picker dialog
        Calendar c = Calendar.getInstance();
        new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
            String date = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, dayOfMonth);
            etDate.setText(date); // Set selected date to EditText
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void showToast(int resId) {
        Toast.makeText(this, resId, Toast.LENGTH_SHORT).show();
    }

    private boolean validateInput() {
        boolean isValid = true;
        String errorMsg = getString(R.string.field_required);

        // Check required fields
        if (etName.getText().toString().trim().isEmpty()) {
            etName.setError(errorMsg);
            isValid = false;
        }
        if (etLocation.getText().toString().trim().isEmpty()) {
            etLocation.setError(errorMsg);
            isValid = false;
        }
        if (etDate.getText().toString().trim().isEmpty()) {
            etDate.setError(errorMsg);
            isValid = false;
        }
        if (etLength.getText().toString().trim().isEmpty()) {
            etLength.setError(errorMsg);
            isValid = false;
        }
        if (etDifficulty.getText().toString().trim().isEmpty()) {
            etDifficulty.setError(errorMsg);
            isValid = false;
        }

        if (!isValid) {
            showToast(R.string.fill_required_fields); // Notify user to fill required fields
        }

        return isValid;
    }

    private void clearErrors() {
        // Clear all EditText errors
        etName.setError(null);
        etLocation.setError(null);
        etDate.setError(null);
        etLength.setError(null);
        etDifficulty.setError(null);
    }

    private ContentValues createContentValues() {
        // Create ContentValues object to save or update hike
        ContentValues cv = new ContentValues();
        cv.put(DatabaseHelper.COL_NAME, etName.getText().toString().trim());
        cv.put(DatabaseHelper.COL_LOCATION, etLocation.getText().toString().trim());
        cv.put(DatabaseHelper.COL_DATE, etDate.getText().toString().trim());
        cv.put(DatabaseHelper.COL_PARKING, switchParking.isChecked() ? getString(R.string.yes) : getString(R.string.no));
        cv.put(DatabaseHelper.COL_LENGTH, etLength.getText().toString().trim());
        cv.put(DatabaseHelper.COL_DIFFICULTY, etDifficulty.getText().toString().trim());
        cv.put(DatabaseHelper.COL_DESCRIPTION, etDescription.getText().toString().trim());
        cv.put(DatabaseHelper.COL_TERRAIN, etTerrain.getText().toString().trim());
        cv.put(DatabaseHelper.COL_WEATHER, etWeather.getText().toString().trim());
        return cv;
    }
}
