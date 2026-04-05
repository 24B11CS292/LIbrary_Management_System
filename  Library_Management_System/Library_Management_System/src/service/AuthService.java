package service;

import database.DBConnection;
import java.sql.*;
import java.util.regex.*;

public class AuthService {

    private static boolean isStrongPassword(String password) {
        String regex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@#$%^&+=!]).{8,}$";
        return Pattern.matches(regex, password);
    }

    public static boolean registerStudent(String username, String password, String confirmPassword, String rollno) {
        if (!username.startsWith("studentname")) return false;
        if (!password.equals(confirmPassword)) return false;
        if (!isStrongPassword(password)) return false;

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO users(username,password,role,rollno) VALUES(?,?,?,?)"
            );
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, "student");
            ps.setString(4, rollno);
            ps.executeUpdate();
            return true;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }

    // ✅ Return a string with id + username
    public static String loginStudent(String rollno, String password) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT id, username, password FROM users WHERE rollno=? AND role='student'"
            );
            ps.setString(1, rollno);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getString("password").equals(password)) {
                return "student:" + rs.getInt("id") + ":" + rs.getString("username");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public static String loginLibrarian(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(
                "SELECT id, username, password FROM users WHERE username=? AND role='librarian'"
            );
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next() && rs.getString("password").equals(password)) {
                return "librarian:" + rs.getInt("id") + ":" + rs.getString("username");
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }
}