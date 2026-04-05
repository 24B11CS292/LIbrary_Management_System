package service;

import database.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentService {

    // 🔹 Fetch all books borrowed by a student
    public static String[][] getTakenBooks(int studentId) {
        List<String[]> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT bk.name, bk.author, bk.quantity, " +
                "br.borrow_date, br.submission_datetime, " +
                "br.returned_date, br.fine, br.status " +
                "FROM borrow br " +
                "JOIN books bk ON br.book_id = bk.book_id " +
                "WHERE br.student_id=?"
            );
            ps.setInt(1, studentId);   // ✅ Java replaces ? with actual studentId
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    rs.getString("name"),                                // Book name
                    rs.getString("author"),                              // Author
                    String.valueOf(rs.getInt("quantity")),               // Quantity from books
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A",
                    rs.getTimestamp("submission_datetime") != null ? rs.getTimestamp("submission_datetime").toString() : "N/A",
                    rs.getTimestamp("returned_date") != null ? rs.getTimestamp("returned_date").toString() : "N/A",
                    String.valueOf(rs.getDouble("fine")),                // Fine stored in borrow
                    rs.getString("status")                               // REQUESTED / BORROWED / RETURNED
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return rows.toArray(new String[0][]);
    }
}