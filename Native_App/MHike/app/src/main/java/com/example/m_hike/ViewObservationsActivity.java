package com.example.m_hike;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;
import java.util.HashMap;

public class ViewObservationsActivity extends AppCompatActivity {
    private static final String TAG = "ViewObservations";

    DatabaseHelper db; // Database helper
    ListView obsList; // ListView to show observations
    MaterialToolbar toolbar; // Toolbar
    TextView tvEmptyView; // TextView for empty state
    ArrayList<HashMap<String, String>> obsData; // List to hold observations
    ObservationAdapter adapter; // Custom adapter for ListView

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_observations);

        db = new DatabaseHelper(this); // Initialize database helper
        obsList = findViewById(R.id.obsList); // Bind ListView
        toolbar = findViewById(R.id.toolbarView); // Bind toolbar
        tvEmptyView = findViewById(R.id.tvEmptyView); // Bind empty view

        toolbar.setNavigationOnClickListener(v -> finish()); // Toolbar back button
        obsList.setEmptyView(tvEmptyView); // Set empty view for ListView

        loadObservations(); // Load all observations
    }

    private void loadObservations() {
        obsData = new ArrayList<>(); // Initialize observation list

        try (Cursor c = db.getAllObservations()) { // Get all observations from DB
            if (c == null) {
                Log.e(TAG, "Cursor is null");
                Toast.makeText(this, "Error loading observations", Toast.LENGTH_SHORT).show();
                return;
            }

            if (c.moveToFirst()) { // Iterate through observations
                do {
                    HashMap<String, String> map = new HashMap<>();
                    map.put("id", c.getString(c.getColumnIndexOrThrow(DatabaseHelper.OBS_ID)));
                    map.put("hike_id", c.getString(c.getColumnIndexOrThrow(DatabaseHelper.OBS_HIKE_ID)));
                    map.put("observation", c.getString(c.getColumnIndexOrThrow(DatabaseHelper.OBS_TEXT)));
                    map.put("time", c.getString(c.getColumnIndexOrThrow(DatabaseHelper.OBS_TIME)));
                    map.put("comment", c.getString(c.getColumnIndexOrThrow(DatabaseHelper.OBS_COMMENT))); // Add comment

                    // Get hike name from Hike ID
                    try (Cursor hikeCursor = db.getHikeById(Integer.parseInt(map.get("hike_id")))) {
                        if (hikeCursor != null && hikeCursor.moveToFirst()) {
                            map.put("hike_name", hikeCursor.getString(hikeCursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME)));
                        } else {
                            map.put("hike_name", "Unknown Hike");
                        }
                    }

                    obsData.add(map); // Add map to observation list
                } while (c.moveToNext());
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading observations: " + e.getMessage(), e);
        }

        adapter = new ObservationAdapter(this, obsData); // Initialize adapter
        obsList.setAdapter(adapter); // Set adapter to ListView
    }

    // Custom adapter class for displaying observations
    class ObservationAdapter extends ArrayAdapter<HashMap<String, String>> {

        ObservationAdapter(Context context, ArrayList<HashMap<String, String>> data) {
            super(context, R.layout.observation_list_item, data);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            HashMap<String, String> obs = getItem(position); // Get observation

            if (convertView == null) { // Inflate view if null
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.observation_list_item, parent, false);
            }

            TextView tvObservation = convertView.findViewById(R.id.tvObservationItem); // Observation text
            TextView tvTime = convertView.findViewById(R.id.tvTimeItem); // Observation time
            TextView tvComment = convertView.findViewById(R.id.tvCommentItem); // Comment
            ImageButton btnEdit = convertView.findViewById(R.id.btnEditObs); // Edit button
            ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteObs); // Delete button

            tvObservation.setText(obs.get("hike_name") + ": " + obs.get("observation")); // Set hike name and observation
            tvTime.setText(obs.get("time")); // Set time

            // Show comment if exists
            String comment = obs.get("comment");
            if (comment != null && !comment.isEmpty()) {
                tvComment.setText("Comment: \"" + comment + "\"");
                tvComment.setVisibility(View.VISIBLE);
            } else {
                tvComment.setVisibility(View.GONE);
            }

            btnEdit.setOnClickListener(v -> editObservation(obs)); // Edit click listener
            btnDelete.setOnClickListener(v -> deleteObservation(obs)); // Delete click listener

            return convertView;
        }

        private void editObservation(HashMap<String, String> obs) {
            AlertDialog.Builder builder = new AlertDialog.Builder(ViewObservationsActivity.this);
            builder.setTitle("Edit Observation");

            View dialogView = LayoutInflater.from(ViewObservationsActivity.this)
                    .inflate(R.layout.dialog_edit_observation, null);

            EditText etEditObs = dialogView.findViewById(R.id.etEditObsText); // Edit observation
            EditText etEditComment = dialogView.findViewById(R.id.etEditObsComment); // Edit comment

            etEditObs.setText(obs.get("observation")); // Set existing observation
            etEditComment.setText(obs.get("comment")); // Set existing comment

            builder.setView(dialogView);

            builder.setPositiveButton("Save", (dialog, which) -> {
                String newObsText = etEditObs.getText().toString().trim();
                String newComment = etEditComment.getText().toString().trim();

                if (newObsText.isEmpty()) { // Validate input
                    Toast.makeText(ViewObservationsActivity.this, "Observation cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                ContentValues cv = new ContentValues();
                cv.put("Observation", newObsText);
                cv.put("Comment", newComment);

                int id = Integer.parseInt(obs.get("id"));
                boolean success = db.updateObservation(id, cv); // Update observation in DB

                if (success) {
                    Toast.makeText(ViewObservationsActivity.this, "Observation updated", Toast.LENGTH_SHORT).show();
                    loadObservations(); // Refresh list
                } else {
                    Toast.makeText(ViewObservationsActivity.this, "Error updating", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("Cancel", null); // Cancel button
            builder.show(); // Show dialog
        }

        private void deleteObservation(HashMap<String, String> obs) {
            new AlertDialog.Builder(ViewObservationsActivity.this)
                    .setTitle("Delete Observation?")
                    .setMessage("Are you sure you want to delete this observation?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        int id = Integer.parseInt(obs.get("id"));
                        boolean success = db.deleteObservation(id); // Delete from DB

                        if (success) {
                            Toast.makeText(ViewObservationsActivity.this,
                                    "Observation deleted",
                                    Toast.LENGTH_SHORT).show();
                            loadObservations(); // Refresh list
                        } else {
                            Toast.makeText(ViewObservationsActivity.this,
                                    "Error deleting observation",
                                    Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadObservations(); // Reload observations when returning to activity
    }
}
