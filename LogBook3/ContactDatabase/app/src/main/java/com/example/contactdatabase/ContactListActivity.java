package com.example.contactdatabase;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;import java.util.List;

public class ContactListActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts_table);

        RecyclerView recyclerView = findViewById(R.id.recyclerViewContacts);
        Button buttonBack = findViewById(R.id.buttonBack);
        buttonBack.setOnClickListener(v -> finish());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        ContactAdapter adapter = new ContactAdapter();
        recyclerView.setAdapter(adapter);

        try (DatabaseHelper databaseHelper = new DatabaseHelper(this)) {
            List<Contact> contacts = databaseHelper.getAllContacts();
            adapter.setContactList(contacts);
        }
    }
}
