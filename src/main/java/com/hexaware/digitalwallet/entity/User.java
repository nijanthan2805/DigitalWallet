package com.hexaware.digitalwallet.entity;

public class User {
    private int userId;
    private String fullName;
    private String email;
    private String phone;
    private String kycLevel;

    public User(int userId, String fullName, String email, String phone, String kycLevel) {
        this.userId = userId; this.fullName = fullName; this.email = email;
        this.phone = phone; this.kycLevel = kycLevel;
    }
    public int getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getKycLevel() { return kycLevel; }
}
