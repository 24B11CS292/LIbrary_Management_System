package service;

import database.DBConnection;
import java.sql.*;
import java.util.*;

public class RequestService {

    // ---------------- STUDENT METHODS ----------------

    // Student creates a borrow request
    public static void createBorrowRequest(int studentId, String bookName) {
        try (Connection conn = DBConnection.getConnection()) {
            String bookQuery = "SELECT book_id FROM books WHERE name=?";
            PreparedStatement psBook = conn.prepareStatement(bookQuery);
            psBook.setString(1, bookName);
            ResultSet rsBook = psBook.executeQuery();

            if (!rsBook.next()) return;
            int bookId = rsBook.getInt("book_id");

            String insert = "INSERT INTO borrow (student_id, book_id, borrow_date, status, approved) " +
                            "VALUES (?,?,CURDATE(),'REQUESTED',FALSE)";
            PreparedStatement ps = conn.prepareStatement(insert);
            ps.setInt(1, studentId);
            ps.setInt(2, bookId);
            ps.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, studentId);
            psNotif.setString(2, "Borrow request submitted for " + bookName);
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Student creates a book request
    public static void createBookRequest(int studentId, String bookName, String authorName, String category) {
        try (Connection conn = DBConnection.getConnection()) {
            String insert = "INSERT INTO book_requests (student_id, book_name, author_name, request_date, status, category) " +
                            "VALUES (?,?,?,NOW(),'PENDING',?)";
            PreparedStatement ps = conn.prepareStatement(insert);
            ps.setInt(1, studentId);
            ps.setString(2, bookName);
            ps.setString(3, authorName);
            ps.setString(4, category != null ? category : "Unknown");
            ps.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, studentId);
            psNotif.setString(2, "Book request submitted for " + bookName);
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Student views their borrow records
    public static String[][] getStudentBorrowRecords(int studentId) {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT bk.name, bk.author, bk.quantity, b.borrow_date, b.submission_datetime, " +
                           "b.returned_date, b.fine, b.status " +
                           "FROM borrow b JOIN books bk ON b.book_id=bk.book_id WHERE b.student_id=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("name"),
                    rs.getString("author"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getTimestamp("submission_datetime") != null ? rs.getTimestamp("submission_datetime").toString() : "N/A",
                    rs.getTimestamp("returned_date") != null ? rs.getTimestamp("returned_date").toString() : "N/A",
                    String.valueOf(rs.getDouble("fine")),
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // ---------------- LIBRARIAN METHODS ----------------

    // Accept Borrow Request
    public static void acceptBorrowRequest(String studentId, String bookName,
                                           String submissionDate, String finePerDay,
                                           int quantity, String category) {
        try (Connection conn = DBConnection.getConnection()) {
            String bookQuery = "SELECT book_id FROM books WHERE name = ?";
            PreparedStatement psBook = conn.prepareStatement(bookQuery);
            psBook.setString(1, bookName);
            ResultSet rsBook = psBook.executeQuery();

            int bookId;
            if (rsBook.next()) {
                bookId = rsBook.getInt("book_id");
            } else {
                // If book not found, insert it
                String insertBook = "INSERT INTO books(name, author, quantity, category) VALUES(?,?,?,?)";
                PreparedStatement psInsert = conn.prepareStatement(insertBook, Statement.RETURN_GENERATED_KEYS);
                psInsert.setString(1, bookName);
                psInsert.setString(2, "Unknown");
                psInsert.setInt(3, quantity);
                psInsert.setString(4, category);
                psInsert.executeUpdate();
                ResultSet keys = psInsert.getGeneratedKeys();
                keys.next();
                bookId = keys.getInt(1);
            }

            String update = "UPDATE borrow SET status='BORROWED', approved=TRUE, " +
                            "submission_datetime=?, fine=? WHERE student_id=? AND book_id=? AND status='REQUESTED'";
            PreparedStatement ps = conn.prepareStatement(update);
            ps.setTimestamp(1, Timestamp.valueOf(submissionDate + " 00:00:00"));
            ps.setBigDecimal(2, new java.math.BigDecimal(finePerDay));
            ps.setInt(3, Integer.parseInt(studentId));
            ps.setInt(4, bookId);
            ps.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, Integer.parseInt(studentId));
            psNotif.setString(2, "Your borrow request for " + bookName + " has been approved.");
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Accept Book Request
    public static void acceptBookRequest(String studentId, String bookName, String authorName,
                                         int quantity, String category) {
        try (Connection conn = DBConnection.getConnection()) {
            String insert = "INSERT INTO books(name, author, quantity, category) VALUES(?,?,?,?)";
            PreparedStatement psInsert = conn.prepareStatement(insert);
            psInsert.setString(1, bookName);
            psInsert.setString(2, authorName);
            psInsert.setInt(3, quantity);
            psInsert.setString(4, category);
            psInsert.executeUpdate();

            String update = "UPDATE book_requests SET status='APPROVED' WHERE student_id=? AND book_name=? AND status='PENDING'";
            PreparedStatement psUpdate = conn.prepareStatement(update);
            psUpdate.setInt(1, Integer.parseInt(studentId));
            psUpdate.setString(2, bookName);
            psUpdate.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, Integer.parseInt(studentId));
            psNotif.setString(2, "Your book request for " + bookName + " has been approved.");
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Ignore Borrow Request
    public static void ignoreBorrowRequest(String studentId, String bookName) {
        try (Connection conn = DBConnection.getConnection()) {
            String update = "UPDATE borrow SET status='REJECTED', approved=FALSE " +
                            "WHERE student_id=? AND book_id=(SELECT book_id FROM books WHERE name=?) AND status='REQUESTED'";
            PreparedStatement ps = conn.prepareStatement(update);
            ps.setInt(1, Integer.parseInt(studentId));
            ps.setString(2, bookName);
            ps.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, Integer.parseInt(studentId));
            psNotif.setString(2, "Your borrow request for " + bookName + " has been rejected.");
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Ignore Book Request
    public static void ignoreBookRequest(String studentId, String bookName) {
        try (Connection conn = DBConnection.getConnection()) {
            String update = "UPDATE book_requests SET status='REJECTED' " +
                            "WHERE student_id=? AND book_name=? AND status='PENDING'";
            PreparedStatement ps = conn.prepareStatement(update);
            ps.setInt(1, Integer.parseInt(studentId));
            ps.setString(2, bookName);
            ps.executeUpdate();

            // Notification
            String notif = "INSERT INTO notifications (student_id, message, notification_date) VALUES (?,?,NOW())";
            PreparedStatement psNotif = conn.prepareStatement(notif);
            psNotif.setInt(1, Integer.parseInt(studentId));
            psNotif.setString(2, "Your book request for " + bookName + " has been rejected.");
            psNotif.executeUpdate();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Fetch Borrow Requests (pending ones) with rollno
    public static String[][] getBorrowRequests() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT b.student_id, u.username, u.rollno, bk.name, b.borrow_date, b.status " +
                           "FROM borrow b JOIN users u ON b.student_id=u.id " +
                           "JOIN books bk ON b.book_id=bk.book_id WHERE b.status='REQUESTED'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("student_id")),
                    rs.getString("username"),
                    rs.getString("rollno"),
                    rs.getString("name"),
                    rs.getDate("borrow_date").toString(),
                    rs.getString("status"),
                    "" // Action column placeholder
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // Fetch Book Requests (pending ones) with rollno
    public static String[][] getBookRequests() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT br.student_id, u.username, u.rollno, br.book_name, br.author_name, br.request_date, br.status, br.category " +
                           "FROM book_requests br JOIN users u ON br.student_id=u.id WHERE br.status='PENDING'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("student_id")),
                    rs.getString("username"),
                    rs.getString("rollno"),
                    rs.getString("book_name"),
                    rs.getString("author_name"),
                    rs.getTimestamp("request_date").toString(),
                    rs.getString("status"),
                    rs.getString("category") != null ? rs.getString("category") : "N/A",
                    "" // Action column placeholder
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }
}