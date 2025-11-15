package com.example.contactdatabase;

public class Contact {
    private long id;
    private String name;
    private String birthDate;
    private String email;
    private int avatarResId;

    public Contact() {
    }

    public Contact(String name, String birthDate, String email, int avatarResId) {
        this.name = name;
        this.birthDate = birthDate;
        this.email = email;
        this.avatarResId = avatarResId;
    }

    public Contact(long id, String name, String birthDate, String email, int avatarResId) {
        this.id = id;
        this.name = name;
        this.birthDate = birthDate;
        this.email = email;
        this.avatarResId = avatarResId;
    }
    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBirthDate() {
        return birthDate;
    }

    public String getEmail() {
        return email;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    // Setters
    public void setId(long id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setBirthDate(String birthDate) {
        this.birthDate = birthDate;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setAvatarResId(int avatarResId) {
        this.avatarResId = avatarResId;
    }
}