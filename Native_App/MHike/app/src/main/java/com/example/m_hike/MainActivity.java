package com.example.m_hike;

import android.content.Context;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";

    DatabaseHelper db;
    ListView listView;
    ArrayList<HikeItem> hikeList;
    HikeAdapter adapter;

    FloatingActionButton fabAddHike;
    EditText etKeyword;
    Button btnReset;
    Button btnDeleteAll;

    // Launcher to receive result from AddHikeActivity when adding or editing a hike
    private final ActivityResultLauncher<Intent> addHikeLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Log.d(TAG, "Returned from AddHikeActivity, refreshing list");
                    loadHikes(etKeyword.getText().toString().trim());
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize database and UI elements
        db = new DatabaseHelper(this);
        listView = findViewById(R.id.listView);
        fabAddHike = findViewById(R.id.fabAddHike);
        etKeyword = findViewById(R.id.etKeyword);
        btnReset = findViewById(R.id.btnReset);
        btnDeleteAll = findViewById(R.id.btnDeleteAll);

        // Create list + adapter
        hikeList = new ArrayList<>();
        adapter = new HikeAdapter(this, hikeList);
        listView.setAdapter(adapter);

        // Setup all listeners
        setupListeners();

        // Load all hikes when app starts
        loadHikes("");
    }

    // Setup listeners for buttons and search input
    private void setupListeners() {

        // Floating button: go to add hike screen
        fabAddHike.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddHikeActivity.class);
            addHikeLauncher.launch(intent);
        });

        // Live search: reload hikes while user is typing
        etKeyword.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadHikes(s.toString().trim());
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Reset search
        btnReset.setOnClickListener(v -> {
            etKeyword.setText("");
            loadHikes("");
        });

        // Delete all hikes
        btnDeleteAll.setOnClickListener(v -> {
            new AlertDialog.Builder(MainActivity.this)
                    .setTitle(R.string.delete_all_hikes_title)
                    .setMessage(R.string.delete_all_hikes_message)
                    .setPositiveButton(R.string.delete_button, (dialog, which) -> {
                        db.deleteAllHikes();
                        Toast.makeText(MainActivity.this, "All hikes deleted", Toast.LENGTH_SHORT).show();
                        loadHikes("");
                    })
                    .setNegativeButton(R.string.cancel_button, null)
                    .show();
        });
    }

    // Load hikes from the database (filtered by keyword)
    private void loadHikes(String keyword) {
        Log.d(TAG, "Loading hikes with keyword: " + keyword);

        hikeList.clear();

        try (Cursor cursor = db.getAllHikes(keyword)) {

            if (cursor != null && cursor.moveToFirst()) {

                do {
                    // Read data from database cursor
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                    String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION));
                    String date = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DATE));

                    // Add hike to list
                    hikeList.add(new HikeItem(id, name, location, date));

                } while (cursor.moveToNext());

            } else {
                Log.d(TAG, "No hikes found");
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading hikes", e);
            Toast.makeText(this, "Error loading hikes", Toast.LENGTH_SHORT).show();
        }

        adapter.notifyDataSetChanged(); // Update ListView UI
    }

    // Model class for a hike item
    static class HikeItem {
        int id;
        String name, location, date;

        HikeItem(int id, String name, String location, String date) {
            this.id = id;
            this.name = name;
            this.location = location;
            this.date = date;
        }
    }

    // Custom adapter for displaying hikes in the ListView
    class HikeAdapter extends ArrayAdapter<HikeItem> {
        private final Context context;

        // ViewHolder pattern (better ListView performance)
        private class ViewHolder {
            TextView tvName;
            TextView tvLocation;
            ImageButton btnAddObs;
            ImageButton btnEdit;
            ImageButton btnDelete;
            ImageButton btnDetails;
        }

        public HikeAdapter(Context context, ArrayList<HikeItem> hikes) {
            super(context, R.layout.list_view, hikes);
            this.context = context;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            ViewHolder holder;

            // If view is not created yet, inflate new layout
            if (convertView == null) {
                LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
                convertView = inflater.inflate(R.layout.list_view, parent, false);

                holder = new ViewHolder();
                holder.tvName = convertView.findViewById(R.id.tvHikeName);
                holder.tvLocation = convertView.findViewById(R.id.tvHikeLocation);
                holder.btnAddObs = convertView.findViewById(R.id.btnAddObs);
                holder.btnEdit = convertView.findViewById(R.id.btnEdit);
                holder.btnDelete = convertView.findViewById(R.id.btnDelete);
                holder.btnDetails = convertView.findViewById(R.id.btnDetails);

                convertView.setTag(holder);

            } else {
                holder = (ViewHolder) convertView.getTag();
            }

            HikeItem hike = getItem(position);

            if (hike != null) {

                // Set text fields
                holder.tvName.setText(hike.name);
                holder.tvLocation.setText(getString(R.string.location_date_format, hike.location, hike.date));

                // Add Observation
                holder.btnAddObs.setOnClickListener(v -> {
                    Intent obsIntent = new Intent(context, ObservationActivity.class);
                    obsIntent.putExtra("HIKE_ID", hike.id);
                    context.startActivity(obsIntent);
                });

                // View Details
                holder.btnDetails.setOnClickListener(v -> {
                    Intent detailIntent = new Intent(context, HikeDetailActivity.class);
                    detailIntent.putExtra("HIKE_ID", hike.id);
                    context.startActivity(detailIntent);
                });

                // Edit Hike
                holder.btnEdit.setOnClickListener(v -> {
                    Intent editIntent = new Intent(context, AddHikeActivity.class);
                    editIntent.putExtra("EDIT_ID", hike.id);
                    addHikeLauncher.launch(editIntent);
                });

                // Delete Hike
                holder.btnDelete.setOnClickListener(v -> {
                    new AlertDialog.Builder(context)
                            .setTitle(R.string.delete_hike_title)
                            .setMessage(getString(R.string.delete_hike_message, hike.name))
                            .setPositiveButton(R.string.delete_button, (dialog, which) -> {
                                db.deleteHike(hike.id);
                                Toast.makeText(context, "Deleted successfully", Toast.LENGTH_SHORT).show();
                                loadHikes(etKeyword.getText().toString().trim());
                            })
                            .setNegativeButton(R.string.cancel_button, null)
                            .show();
                });
            }

            return convertView;
        }
    }
}
