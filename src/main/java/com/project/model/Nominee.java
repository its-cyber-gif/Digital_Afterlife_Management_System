package com.project.model;

public class Nominee {

    private int nomineeId;
    private int userId;
    private String name;
    private String relationship;
    private String username;
    private String password;
    private String email;
    private String phone;
    private java.sql.Date dateOfBirth;
    private String govtId;
    private String gender;

    public Nominee() {}

    public Nominee(int nomineeId, int userId, String name, String relationship, String username, String password, String email, String phone, java.sql.Date dateOfBirth, String govtId, String gender) {
        this.nomineeId = nomineeId;
        this.userId = userId;
        this.name = name;
        this.relationship = relationship;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.govtId = govtId;
        this.gender = gender;
    }

    public Nominee(int userId, String name, String relationship, String username, String password, String email, String phone, java.sql.Date dateOfBirth, String govtId, String gender) {
        this.userId = userId;
        this.name = name;
        this.relationship = relationship;
        this.username = username;
        this.password = password;
        this.email = email;
        this.phone = phone;
        this.dateOfBirth = dateOfBirth;
        this.govtId = govtId;
        this.gender = gender;
    }

    public int getNomineeId() {
        return nomineeId;
    }

    public void setNomineeId(int nomineeId) {
        this.nomineeId = nomineeId;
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

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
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

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public java.sql.Date getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(java.sql.Date dateOfBirth) { this.dateOfBirth = dateOfBirth; }

    public String getGovtId() { return govtId; }
    public void setGovtId(String govtId) { this.govtId = govtId; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    @Override
    public String toString() {
        return "Nominee{" +
                "nomineeId=" + nomineeId +
                ", userId=" + userId +
                ", name='" + name + '\'' +
                ", relationship='" + relationship + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", govtId='" + govtId + '\'' +
                ", gender='" + gender + '\'' +
                '}';
    }
}
