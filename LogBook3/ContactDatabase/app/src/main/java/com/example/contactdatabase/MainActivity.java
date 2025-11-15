package com.example.contactdatabase;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    private EditText editTextName, editTextBirthDate, editTextEmail;
    private ImageView imageViewAvatar;
    private DatabaseHelper databaseHelper;
    private int selectedAvatarResId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        editTextName = findViewById(R.id.editTextName);
        editTextBirthDate = findViewById(R.id.editTextBirthDate);
        editTextEmail = findViewById(R.id.editTextEmail);
        imageViewAvatar = findViewById(R.id.imageViewAvatar);
        Button buttonAddContact = findViewById(R.id.buttonAddContact);
        Button buttonViewContacts = findViewById(R.id.buttonViewContacts);
        Button buttonSelectAvatar = findViewById(R.id.buttonSelectAvatar);

        // Set default avatar
        selectedAvatarResId = AvatarResources.getDefaultAvatar();
        imageViewAvatar.setImageResource(selectedAvatarResId);

        // Select Avatar button click listener
        buttonSelectAvatar.setOnClickListener(v -> showAvatarSelectionDialog());

        // Add Contact button click listener
        buttonAddContact.setOnClickListener(v -> addContact());

        // View Contacts button click listener
        buttonViewContacts.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ContactListActivity.class);
            startActivity(intent);
        });
    }

    private void showAvatarSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Select Avatar");

        String[] avatarNames = AvatarResources.getAvatarNames();

        builder.setItems(avatarNames, (dialog, which) -> {
            selectedAvatarResId = AvatarResources.AVATARS[which];
            imageViewAvatar.setImageResource(selectedAvatarResId);
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void addContact() {
        String name = editTextName.getText().toString().trim();
        String birthDate = editTextBirthDate.getText().toString().trim();
        String email = editTextEmail.getText().toString().trim();

        if (name.isEmpty() || birthDate.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        Contact contact = new Contact(name, birthDate, email, selectedAvatarResId);
        long result = databaseHelper.addContact(contact);

        if (result != -1) {
            Toast.makeText(this, "Contact added successfully", Toast.LENGTH_SHORT).show();
            // Clear the input fields
            editTextName.setText("");
            editTextBirthDate.setText("");
            editTextEmail.setText("");
            // Reset to default avatar
            selectedAvatarResId = AvatarResources.getDefaultAvatar();
            imageViewAvatar.setImageResource(selectedAvatarResId);
        } else {
            Toast.makeText(this, "Failed to add contact", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        databaseHelper.close();
    }
}