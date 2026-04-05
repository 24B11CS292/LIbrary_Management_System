package service;

import database.DBConnection;
import java.sql.*;
import java.util.*;

public class NotificationService {

    // Fetch notifications for a student
    public static String[][] getNotificationsForStudent(int studentId) {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT message, notification_date FROM notifications " +
                           "WHERE student_id=? ORDER BY notification_date DESC";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("message"),
                    rs.getTimestamp("notification_date").toString()
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // Utility: send notification to a single student
    public static void sendNotification(int studentId, String message) {
        try (Connection conn = DBConnection.getConnection()) {
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement ps = conn.prepareStatement(notif);
            ps.setInt(1, studentId);
            ps.setString(2, message);
            ps.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Notify all students when a book is added
    public static void notifyBookAdded(String bookName, String author) {
        try (Connection conn = DBConnection.getConnection()) {
            String notif = "INSERT INTO notifications (student_id, message, notification_date) " +
                           "SELECT id, ?, NOW() FROM users WHERE role='student'";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setString(1, "New book added: " + bookName + " by " + author);
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Notify all students when a book is removed
    public static void notifyBookRemoved(String bookName) {
        try (Connection conn = DBConnection.getConnection()) {
            String notif = "INSERT INTO notifications (student_id, message, notification_date) " +
                           "SELECT id, ?, NOW() FROM users WHERE role='student'";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setString(1, "Book removed/updated: " + bookName);
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Send reminders 2 days before submission date
    public static void sendSubmissionReminders() {
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT student_id, book_id, submission_datetime " +
                           "FROM borrow WHERE status='BORROWED'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Timestamp submissionDate = rs.getTimestamp("submission_datetime");
                if (submissionDate != null) {
                    long diffMillis = submissionDate.getTime() - System.currentTimeMillis();
                    long daysRemaining = diffMillis / (1000 * 60 * 60 * 24);

                    if (daysRemaining == 2) {
                        int studentId = rs.getInt("student_id");
                        int bookId = rs.getInt("book_id");

                        sendNotification(studentId, "Reminder: Please submit book ID " + bookId + " within 2 days.");
                    }
                }
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}