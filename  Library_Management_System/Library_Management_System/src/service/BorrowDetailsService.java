package service;

import database.DBConnection;
import java.sql.*;
import java.util.*;

public class BorrowDetailsService {

    // Issued Books (only BORROWED status)
    public static String[][] getIssuedBooksTableData() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT u.rollno, u.username, bk.name, bk.quantity, " +
                           "b.borrow_date, b.submission_datetime, b.returned_date, b.fine, b.status " +
                           "FROM borrow b " +
                           "JOIN users u ON b.student_id = u.id " +
                           "JOIN books bk ON b.book_id = bk.book_id " +
                           "WHERE b.status = 'BORROWED'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("rollno"),
                    rs.getString("username"),
                    rs.getString("name"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getTimestamp("submission_datetime") != null ? rs.getTimestamp("submission_datetime").toString() : "N/A",
                    rs.getTimestamp("returned_date") != null ? rs.getTimestamp("returned_date").toString() : "N/A",
                    String.valueOf(rs.getDouble("fine")),
                    calculateFine(
                        rs.getTimestamp("submission_datetime"),
                        rs.getTimestamp("returned_date"),
                        rs.getString("status"),
                        rs.getDouble("fine")
                    ),
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // All Student Records (any status)
    public static String[][] getAllStudentRecords() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT u.rollno, u.username, bk.name, bk.quantity, " +
                           "b.borrow_date, b.submission_datetime, b.returned_date, b.fine, b.status " +
                           "FROM borrow b " +
                           "JOIN users u ON b.student_id = u.id " +
                           "JOIN books bk ON b.book_id = bk.book_id";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("rollno"),
                    rs.getString("username"),
                    rs.getString("name"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getTimestamp("submission_datetime") != null ? rs.getTimestamp("submission_datetime").toString() : "N/A",
                    rs.getTimestamp("returned_date") != null ? rs.getTimestamp("returned_date").toString() : "N/A",
                    String.valueOf(rs.getDouble("fine")),
                    calculateFine(
                        rs.getTimestamp("submission_datetime"),
                        rs.getTimestamp("returned_date"),
                        rs.getString("status"),
                        rs.getDouble("fine")
                    ),
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // 🔹 Search Student Records by rollno or username
    public static String[][] searchStudentRecords(String keyword) {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT u.rollno, u.username, bk.name, bk.quantity, " +
                           "b.borrow_date, b.submission_datetime, b.returned_date, b.fine, b.status " +
                           "FROM borrow b " +
                           "JOIN users u ON b.student_id = u.id " +
                           "JOIN books bk ON b.book_id = bk.book_id " +
                           "WHERE u.rollno LIKE ? OR u.username LIKE ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("rollno"),
                    rs.getString("username"),
                    rs.getString("name"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getTimestamp("submission_datetime") != null ? rs.getTimestamp("submission_datetime").toString() : "N/A",
                    rs.getTimestamp("returned_date") != null ? rs.getTimestamp("returned_date").toString() : "N/A",
                    String.valueOf(rs.getDouble("fine")),
                    calculateFine(
                        rs.getTimestamp("submission_datetime"),
                        rs.getTimestamp("returned_date"),
                        rs.getString("status"),
                        rs.getDouble("fine")
                    ),
                    rs.getString("status")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // 🔹 Borrow Requests (extended with fine calculation)
    public static String[][] getBorrowRequests() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT u.id AS studentId, u.username, bk.name, b.borrow_date, b.submission_datetime, b.returned_date, b.fine, b.status " +
                           "FROM borrow b " +
                           "JOIN users u ON b.student_id = u.id " +
                           "JOIN books bk ON b.book_id = bk.book_id " +
                           "WHERE b.status = 'REQUESTED'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("studentId"),
                    rs.getString("username"),
                    rs.getString("name"),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getString("status"),
                    calculateFine(
                        rs.getTimestamp("submission_datetime"),
                        rs.getTimestamp("returned_date"),
                        rs.getString("status"),
                        rs.getDouble("fine")
                    )
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // 🔹 Fine calculation helper
    private static String calculateFine(Timestamp submissionDate, Timestamp returnedDate, String status, double finePerDay) {
        if (submissionDate == null) return "0";

        long daysLate = 0;

        if ("RETURNED".equalsIgnoreCase(status) && returnedDate != null) {
            long diffMillis = returnedDate.getTime() - submissionDate.getTime();
            daysLate = diffMillis / (1000 * 60 * 60 * 24);
        } else if ("BORROWED".equalsIgnoreCase(status) || "REQUESTED".equalsIgnoreCase(status)) {
            long diffMillis = System.currentTimeMillis() - submissionDate.getTime();
            daysLate = diffMillis / (1000 * 60 * 60 * 24);
        }

        return daysLate > 0 ? String.valueOf(daysLate * finePerDay) : "0";
    }
}