package com.project.model;

import java.sql.Date;

public class User {

    private int userId;
    private String name;
    private Date dateOfBirth;
    private String panAadhaarPassportNo;
    private String email;
    private String phone;
    private String status;
    private String username;
    private String password;
    private String gender;
    private Date dateOfDeath;

    public User() {}
    public User(int userId, String name, Date dateOfBirth,
                String panAadhaarPassportNo, String email,
                String phone, String status, String username, String password, String gender, Date dateOfDeath) {
        this.userId = userId;
        this.name = name;
        this.dateOfBirth = dateOfBirth;
        this.panAadhaarPassportNo = panAadhaarPassportNo;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.username = username;
        this.password = password;
        this.gender = gender;
        this.dateOfDeath = dateOfDeath;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(Date dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getPanAadhaarPassportNo() {
        return panAadhaarPassportNo;
    }

    public void setPanAadhaarPassportNo(String panAadhaarPassportNo) {
        this.panAadhaarPassportNo = panAadhaarPassportNo;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Date getDateOfDeath() {
        return dateOfDeath;
    }

    public void setDateOfDeath(Date dateOfDeath) {
        this.dateOfDeath = dateOfDeath;
    }
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", name='" + name + '\'' +
                ", dateOfBirth=" + dateOfBirth +
                ", panAadhaarPassportNo='" + panAadhaarPassportNo + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", status='" + status + '\'' +
                ", username='" + username + '\'' +
                ", gender='" + gender + '\'' +
                ", dateOfDeath=" + dateOfDeath +
                '}';
    }
}
