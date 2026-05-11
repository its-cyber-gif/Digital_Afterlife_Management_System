package com.project.model;

import java.sql.Timestamp;

public class Notification {
    private int notificationId;
    private int recipientId;
    private String message;
    private Timestamp createdAt;
    private String readStatus;

    public Notification(int notificationId, int recipientId, String message, Timestamp createdAt, String readStatus) {
        this.notificationId = notificationId;
        this.recipientId = recipientId;
        this.message = message;
        this.createdAt = createdAt;
        this.readStatus = readStatus;
    }

    public int getNotificationId() { return notificationId; }
    public int getRecipientId() { return recipientId; }
    public String getMessage() { return message; }
    public Timestamp getCreatedAt() { return createdAt; }
    public String getReadStatus() { return readStatus; }
}
