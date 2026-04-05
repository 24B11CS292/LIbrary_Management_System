package service;

import database.DBConnection;
import java.sql.*;
import java.util.*;

public class BookService {

    // 🔹 Add book
    public static boolean addBookAuto(String name, String author, String category, int qty) {
        try (Connection conn = DBConnection.getConnection()) {
            String insert = "INSERT INTO books (name, author, category, quantity) VALUES (?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(insert);
            ps.setString(1, name);
            ps.setString(2, author);
            ps.setString(3, category);
            ps.setInt(4, qty);
            int rows = ps.executeUpdate();

            // Notify all students
            NotificationService.notifyBookAdded(name, author);
            return rows > 0;
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }

    public static String removeBookWithCheck(String id, String name, String author, int qty) {
        try (Connection conn = DBConnection.getConnection()) {
            // Reduce quantity
            String update = "UPDATE books SET quantity = quantity - ? WHERE (book_id=? OR name=?) AND author=?";
            PreparedStatement ps = conn.prepareStatement(update);
            ps.setInt(1, qty);
            ps.setString(2, id);
            ps.setString(3, name);
            ps.setString(4, author);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                // Now check if quantity <= 0
                String check = "SELECT quantity FROM books WHERE (book_id=? OR name=?) AND author=?";
                PreparedStatement psCheck = conn.prepareStatement(check);
                psCheck.setString(1, id);
                psCheck.setString(2, name);
                psCheck.setString(3, author);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt("quantity") <= 0) {
                    String delete = "DELETE FROM books WHERE (book_id=? OR name=?) AND author=?";
                    PreparedStatement psDel = conn.prepareStatement(delete);
                    psDel.setString(1, id);
                    psDel.setString(2, name);
                    psDel.setString(3, author);
                    psDel.executeUpdate();
                }
                NotificationService.notifyBookRemoved(name);
                return "Book removed successfully.";
            } else {
                return "Book not found.";
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            return "Error removing book.";
        }
    }

    // 🔹 Search books (by keyword)
    public static String[][] searchBooks(String keyword) {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT book_id, name, author, quantity, category FROM books " +
                           "WHERE name LIKE ? OR author LIKE ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("book_id")),
                    rs.getString("name"),
                    rs.getString("author"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getString("category")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // 🔹 Get all books sorted by name
    public static String[][] getAllBooksSorted() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT book_id, name, author, quantity, category FROM books ORDER BY name ASC";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("book_id")),
                    rs.getString("name"),
                    rs.getString("author"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getString("category")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }

    // 🔹 Get only available books (quantity > 0)
    public static String[][] getAvailableBooks() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT book_id, name, author, quantity, category FROM books WHERE quantity > 0";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("book_id")),
                    rs.getString("name"),
                    rs.getString("author"),
                    String.valueOf(rs.getInt("quantity")),
                    rs.getString("category")
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }
    
    // 🔹 Get issued books (joined with borrow table)
    public static String[][] getIssuedBooks() {
        List<String[]> rows = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection()) {
            String query = "SELECT b.book_id, bk.name, bk.author, u.username, b.borrow_date " +
                           "FROM borrow b JOIN books bk ON b.book_id=bk.book_id " +
                           "JOIN users u ON b.student_id=u.id WHERE b.status='BORROWED'";
            PreparedStatement ps = conn.prepareStatement(query);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                rows.add(new String[]{
                    String.valueOf(rs.getInt("book_id")),
                    rs.getString("name"),
                    rs.getString("author"),
                    rs.getString("username"),
                    rs.getDate("borrow_date") != null ? rs.getDate("borrow_date").toString() : "N/A"
                });
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        return rows.toArray(new String[0][0]);
    }
}