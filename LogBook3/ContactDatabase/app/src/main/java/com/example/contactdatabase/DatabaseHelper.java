package com.example.contactdatabase;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "ContactDB";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE_CONTACT = "contact";

    private static final String KEY_ID = "id";
    private static final String KEY_NAME = "name";
    private static final String KEY_BIRTH_DATE = "birth_date";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_AVATAR = "avatar_res_id";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_CONTACT_TABLE = "CREATE TABLE " + TABLE_CONTACT + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_NAME + " TEXT,"
                + KEY_BIRTH_DATE + " TEXT,"
                + KEY_EMAIL + " TEXT,"
                + KEY_AVATAR + " INTEGER" + ")";
        db.execSQL(CREATE_CONTACT_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Thêm cột avatar_res_id cho database cũ
            db.execSQL("ALTER TABLE " + TABLE_CONTACT + " ADD COLUMN " + KEY_AVATAR + " INTEGER DEFAULT 0");
        }
    }

    public long addContact(Contact contact) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_NAME, contact.getName());
        values.put(KEY_BIRTH_DATE, contact.getBirthDate());
        values.put(KEY_EMAIL, contact.getEmail());
        values.put(KEY_AVATAR, contact.getAvatarResId());

        long id = db.insert(TABLE_CONTACT, null, values);
        db.close();
        return id;
    }

    public List<Contact> getAllContacts() {
        List<Contact> contactList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_CONTACT;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        if (cursor.moveToFirst()) {
            do {
                Contact contact = new Contact();
                contact.setId(cursor.getLong(0));
                contact.setName(cursor.getString(1));
                contact.setBirthDate(cursor.getString(2));
                contact.setEmail(cursor.getString(3));
                contact.setAvatarResId(cursor.getInt(4));
                contactList.add(contact);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return contactList;
    }
}