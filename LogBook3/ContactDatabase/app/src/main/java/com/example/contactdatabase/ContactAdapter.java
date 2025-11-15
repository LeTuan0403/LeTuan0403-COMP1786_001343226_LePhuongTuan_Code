package com.example.contactdatabase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {
    private List<Contact> contactList = new ArrayList<>();

    public static class ContactViewHolder extends RecyclerView.ViewHolder {
        ImageView imageAvatar;
        TextView textId;
        TextView textName;
        TextView textBirthDate;
        TextView textEmail;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            imageAvatar = itemView.findViewById(R.id.imageAvatar);
            textId = itemView.findViewById(R.id.textId);
            textName = itemView.findViewById(R.id.textName);
            textBirthDate = itemView.findViewById(R.id.textBirthDate);
            textEmail = itemView.findViewById(R.id.textEmail);
        }
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact_table, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contactList.get(position);

        // Set avatar
        if (contact.getAvatarResId() != 0) {
            holder.imageAvatar.setImageResource(contact.getAvatarResId());
        } else {
            holder.imageAvatar.setImageResource(AvatarResources.getDefaultAvatar());
        }

        // Set text fields
        holder.textId.setText(String.valueOf(contact.getId()));
        holder.textName.setText(contact.getName());
        holder.textBirthDate.setText(contact.getBirthDate());
        holder.textEmail.setText(contact.getEmail());
    }

    @Override
    public int getItemCount() {
        return contactList.size();
    }

    public void setContactList(List<Contact> contactList) {
        this.contactList = contactList;
        notifyDataSetChanged();
    }
}