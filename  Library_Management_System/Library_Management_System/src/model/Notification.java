package model;

import java.sql.Timestamp;

public class Notification {
    private int id;
    private int studentId;
    private String message;
    private Timestamp notificationDate;

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public Timestamp getNotificationDate() { return notificationDate; }
    public void setNotificationDate(Timestamp notificationDate) { this.notificationDate = notificationDate; }
}