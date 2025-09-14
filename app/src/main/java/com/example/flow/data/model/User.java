package com.example.flow.data.model;

public class User {
    private String uid;
    private String name;
    private String surname;
    private String email;
    private String position;

    public User() { } // нужен Firestore

    public User(String uid, String name, String surname, String email, String position) {
        this.uid = uid;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.position = position;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSurname() { return surname; }
    public void setSurname(String surname) { this.surname = surname; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getFullName() { return (name == null ? "" : name) + " " + (surname == null ? "" : surname); }
}

