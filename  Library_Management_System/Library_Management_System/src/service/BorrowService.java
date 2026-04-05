package service;

import database.DBConnection;
import java.sql.*;

public class BorrowService {

    // Existing borrowBook method
    public static boolean borrowBook(int studentId, String idStr, String name, String author, int qty) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO borrow(student_id, book_id, borrow_date, status, approved) " +
                "SELECT ?, book_id, CURDATE(), 'REQUESTED', FALSE FROM books WHERE (book_id=? OR name=? OR author=?)"
            );
            ps.setInt(1, studentId);
            ps.setString(2, idStr.isEmpty() ? "0" : idStr);
            ps.setString(3, name);
            ps.setString(4, author);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Existing submitBook method (by bookId)
    public static boolean submitBook(int studentId, int bookId) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE borrow SET status='RETURNED', returned_date=NOW() " +
                "WHERE student_id=? AND book_id=? AND status='BORROWED'"
            );
            ps.setInt(1, studentId);
            ps.setInt(2, bookId);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // Existing requestBook method
    public static boolean requestBook(int studentId, String bookName, String authorName) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO book_requests(student_id, book_name, author_name, request_date) VALUES(?,?,?,NOW())"
            );
            ps.setInt(1, studentId);
            ps.setString(2, bookName);
            ps.setString(3, authorName);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 🔹 New method: check if student has borrowed a book by name + author
    public static boolean checkIfBorrowed(int studentId, String bookName, String authorName) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM borrow br " +
                "JOIN books b ON br.book_id = b.book_id " +
                "WHERE br.student_id=? AND b.name=? AND b.author=? AND br.status='BORROWED'"
            );
            ps.setInt(1, studentId);
            ps.setString(2, bookName);
            ps.setString(3, authorName);

            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                return true;
            }
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // 🔹 New method: submit book by name + author
    public static boolean submitBookByName(int studentId, String bookName, String authorName) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "UPDATE borrow br " +
                "JOIN books b ON br.book_id = b.book_id " +
                "SET br.status='RETURNED', br.returned_date=NOW() " +
                "WHERE br.student_id=? AND b.name=? AND b.author=? AND br.status='BORROWED'"
            );
            ps.setInt(1, studentId);
            ps.setString(2, bookName);
            ps.setString(3, authorName);

            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}