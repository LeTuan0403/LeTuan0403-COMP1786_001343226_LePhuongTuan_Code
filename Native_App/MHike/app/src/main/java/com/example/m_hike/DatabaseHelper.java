package com.example.m_hike;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String TAG = "DatabaseHelper";
    public static final String DATABASE_NAME = "MHikeDB.db";
    private static final int DATABASE_VERSION = 3;

    // Hike table
    public static final String TABLE_HIKES = "Hikes";
    public static final String COL_ID = "ID";
    public static final String COL_NAME = "Name";
    public static final String COL_LOCATION = "Location";
    public static final String COL_DATE = "Date";
    public static final String COL_PARKING = "Parking";
    public static final String COL_LENGTH = "Length";
    public static final String COL_DIFFICULTY = "Difficulty";
    public static final String COL_DESCRIPTION = "Description";
    public static final String COL_TERRAIN = "Terrain";
    public static final String COL_WEATHER = "Weather";

    // Observation table
    public static final String TABLE_OBS = "Observations";
    public static final String OBS_ID = "ObsID";
    public static final String OBS_HIKE_ID = "HikeID"; // FK to Hikes.ID
    public static final String OBS_TEXT = "Observation";
    public static final String OBS_TIME = "Time";
    public static final String OBS_COMMENT = "Comment";

    // SQL create statements
    private static final String CREATE_TABLE_HIKES = "CREATE TABLE " + TABLE_HIKES + " (" +
            COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            COL_NAME + " TEXT, " +
            COL_LOCATION + " TEXT, " +
            COL_DATE + " TEXT, " +
            COL_PARKING + " TEXT, " +
            COL_LENGTH + " TEXT, " +
            COL_DIFFICULTY + " TEXT, " +
            COL_DESCRIPTION + " TEXT, " +
            COL_TERRAIN + " TEXT, " +
            COL_WEATHER + " TEXT)";

    private static final String CREATE_TABLE_OBS = "CREATE TABLE " + TABLE_OBS + " (" +
            OBS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
            OBS_HIKE_ID + " INTEGER, " +
            OBS_TEXT + " TEXT, " +
            OBS_TIME + " TEXT, " +
            OBS_COMMENT + " TEXT, " +
            "FOREIGN KEY(" + OBS_HIKE_ID + ") REFERENCES " + TABLE_HIKES + "(" + COL_ID + ") ON DELETE CASCADE)";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d(TAG, "onCreate: Creating database tables");
        db.execSQL(CREATE_TABLE_HIKES); // Create hikes table
        db.execSQL(CREATE_TABLE_OBS);   // Create observations table
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w(TAG, "onUpgrade: Upgrading database from version " + oldVersion + " to " + newVersion);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HIKES); // Drop old hikes table
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_OBS);   // Drop old observations table
        onCreate(db); // Recreate DB
    }

    @Override
    public void onOpen(SQLiteDatabase db) {
        super.onOpen(db);
        if (!db.isReadOnly()) {
            db.execSQL("PRAGMA foreign_keys=ON;"); // Enable foreign keys
        }
    }

    // Insert a hike
    public boolean insertHike(ContentValues values) {
        Log.d(TAG, "insertHike called");
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            long result = db.insert(TABLE_HIKES, null, values);
            Log.d(TAG, "Insert hike result: " + result);
            return result != -1;
        } catch (Exception e) {
            Log.e(TAG, "Error inserting hike: " + e.getMessage(), e);
            return false;
        }
    }

    // Update a hike by ID
    public boolean updateHike(int id, ContentValues values) {
        Log.d(TAG, "updateHike called for id: " + id);
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            int result = db.update(TABLE_HIKES, values, COL_ID + "=?",
                    new String[]{String.valueOf(id)});
            Log.d(TAG, "Update hike result: " + result);
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error updating hike: " + e.getMessage(), e);
            return false;
        }
    }

    // Delete a hike by ID
    public boolean deleteHike(int id) {
        Log.d(TAG, "deleteHike called for id: " + id);
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            int result = db.delete(TABLE_HIKES, COL_ID + "=?",
                    new String[]{String.valueOf(id)});
            Log.d(TAG, "Delete hike result: " + result);
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting hike: " + e.getMessage(), e);
            return false;
        }
    }

    // Delete all hikes
    public boolean deleteAllHikes() {
        Log.d(TAG, "deleteAllHikes called");
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            int result = db.delete(TABLE_HIKES, null, null);
            Log.d(TAG, "Delete all hikes result: " + result);
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting all hikes: " + e.getMessage(), e);
            return false;
        }
    }

    // Get all hikes (optional keyword filter)
    public Cursor getAllHikes(String keyword) {
        Log.d(TAG, "getAllHikes called with keyword: " + keyword);
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            if (keyword == null || keyword.isEmpty()) {
                return db.rawQuery("SELECT * FROM " + TABLE_HIKES, null);
            } else {
                return db.rawQuery("SELECT * FROM " + TABLE_HIKES +
                        " WHERE " + COL_NAME + " LIKE ?", new String[]{"%" + keyword + "%"});
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting all hikes: " + e.getMessage(), e);
            return null;
        }
    }

    // Get only ID + Name for dropdown
    public Cursor getAllHikeNames() {
        Log.d(TAG, "getAllHikeNames called");
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            return db.rawQuery("SELECT " + COL_ID + ", " + COL_NAME + " FROM " + TABLE_HIKES, null);
        } catch (Exception e) {
            Log.e(TAG, "Error getting hike names: " + e.getMessage(), e);
            return null;
        }
    }

    // Get hike details by ID
    public Cursor getHikeById(int id) {
        Log.d(TAG, "getHikeById called for id: " + id);
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            return db.rawQuery("SELECT * FROM " + TABLE_HIKES + " WHERE " + COL_ID + "=?",
                    new String[]{String.valueOf(id)});
        } catch (Exception e) {
            Log.e(TAG, "Error getting hike by id: " + e.getMessage(), e);
            return null;
        }
    }

    // Insert an observation
    public boolean insertObservation(ContentValues values) {
        Log.d(TAG, "insertObservation called");
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            long result = db.insert(TABLE_OBS, null, values);
            Log.d(TAG, "Insert observation result: " + result);
            return result != -1;
        } catch (Exception e) {
            Log.e(TAG, "Error inserting observation: " + e.getMessage(), e);
            return false;
        }
    }

    // Get all observations
    public Cursor getAllObservations() {
        Log.d(TAG, "getAllObservations called");
        try {
            SQLiteDatabase db = this.getReadableDatabase();
            return db.rawQuery("SELECT * FROM " + TABLE_OBS, null);
        } catch (Exception e) {
            Log.e(TAG, "Error getting all observations: " + e.getMessage(), e);
            return null;
        }
    }

    // Update an observation
    public boolean updateObservation(int id, ContentValues values) {
        Log.d(TAG, "updateObservation called for id: " + id);
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            int result = db.update(TABLE_OBS, values, OBS_ID + "=?",
                    new String[]{String.valueOf(id)});
            Log.d(TAG, "Update observation result: " + result);
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error updating observation: " + e.getMessage(), e);
            return false;
        }
    }

    // Delete an observation by ID
    public boolean deleteObservation(int id) {
        Log.d(TAG, "deleteObservation called for id: " + id);
        try (SQLiteDatabase db = this.getWritableDatabase()) {
            int result = db.delete(TABLE_OBS, OBS_ID + "=?",
                    new String[]{String.valueOf(id)});
            Log.d(TAG, "Delete observation result: " + result);
            return result > 0;
        } catch (Exception e) {
            Log.e(TAG, "Error deleting observation: " + e.getMessage(), e);
            return false;
        }
    }
}
