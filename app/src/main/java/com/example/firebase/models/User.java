package com.example.firebase.models;

public class User {
    private String uid;
    private String email;
    private String fullName;
    private String phone;

    public User() {}

    public User(String uid, String email, String fullName, String phone) {
        this.uid = uid;
        this.email = email;
        this.fullName = fullName;
        this.phone = phone;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}
