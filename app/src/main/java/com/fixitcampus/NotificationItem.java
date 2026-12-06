package com.fixitcampus;

/**
 * Simple model representing a user notification.
 */
public class NotificationItem {
    private int id;
    private int userId;
    private String title;
    private String message;
    private String createdAt;
    private int isRead; // 0 = unread, 1 = read

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public int getIsRead() { return isRead; }
    public void setIsRead(int isRead) { this.isRead = isRead; }

    public boolean isRead() { return isRead == 1; }
}
