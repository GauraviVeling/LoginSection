package com.example.signuploginrealtime;

public class HelperClass {
    private String name;
    private String email;
    private String username;
    private String password;
    private String branch;
    private String uecNumber;

    // 🔹 Default constructor (needed by Firebase)
    public HelperClass() {}

    // 🔹 Parameterized constructor
    public HelperClass(String name, String email, String username, String password, String branch, String uecNumber) {
        this.name = name;
        this.email = email;
        this.username = username;
        this.password = password;
        this.branch = branch;
        this.uecNumber = uecNumber;
    }

    // 🔹 Getters
    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getBranch() {
        return branch;
    }

    public String getUecNumber() {
        return uecNumber;
    }

    // 🔹 Optional Setters (good practice for Firebase data mapping)
    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }

    public void setUecNumber(String uecNumber) {
        this.uecNumber = uecNumber;
    }
}
