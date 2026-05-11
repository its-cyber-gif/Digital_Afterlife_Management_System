package com.project.dao;

import com.project.db.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AuthDAO {

    public static class AuthResult {
        public String role;
        public int id;
        public AuthResult(String role, int id) {
            this.role = role;
            this.id = id;
        }
    }

    public AuthResult authenticate(String username, String password) {
        try (Connection con = DBConnection.getConnection()) {
            String query = "SELECT role, user_id, admin_id, nominee_id, password FROM LOGIN WHERE (username = ? OR CAST(user_id AS CHAR) = ? OR CAST(admin_id AS CHAR) = ? OR CAST(nominee_id AS CHAR) = ?)";
            try (PreparedStatement ps = con.prepareStatement(query)) {
                ps.setString(1, username);
                ps.setString(2, username);
                ps.setString(3, username);
                ps.setString(4, username);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedHash = rs.getString("password");
                        boolean isPasswordValid = false;
                        if (storedHash != null && storedHash.startsWith("$2a$")) {
                            isPasswordValid = org.mindrot.jbcrypt.BCrypt.checkpw(password, storedHash);
                        } else {
                            if (storedHash != null && storedHash.equals(password)) {
                                isPasswordValid = true;
                            }
                        }
                        
                        if (isPasswordValid) {
                            String role = rs.getString("role");
                            int id = 0;
                            if ("User".equalsIgnoreCase(role)) {
                                id = rs.getInt("user_id");
                            } else if ("Admin".equalsIgnoreCase(role)) {
                                id = rs.getInt("admin_id");
                            } else if ("Nominee".equalsIgnoreCase(role)) {
                                id = rs.getInt("nominee_id");
                            }
                            if (id != 0) {
                                return new AuthResult(role, id);
                            }
                        }
                    }
                }
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean changePassword(int id, String role, String newPassword) {
        String column = "";
        if ("User".equalsIgnoreCase(role)) column = "user_id";
        else if ("Admin".equalsIgnoreCase(role)) column = "admin_id";
        else if ("Nominee".equalsIgnoreCase(role)) column = "nominee_id";
        else return false;

        String query = "UPDATE LOGIN SET password = ? WHERE " + column + " = ? AND role = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setString(1, org.mindrot.jbcrypt.BCrypt.hashpw(newPassword, org.mindrot.jbcrypt.BCrypt.gensalt(10)));
            ps.setInt(2, id);
            ps.setString(3, role);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void deleteLogin(int id, String role) {
        String column = "";
        if ("User".equalsIgnoreCase(role)) column = "user_id";
        else if ("Admin".equalsIgnoreCase(role)) column = "admin_id";
        else if ("Nominee".equalsIgnoreCase(role)) column = "nominee_id";
        else return;

        String query = "DELETE FROM LOGIN WHERE " + column + " = ? AND role = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, id);
            ps.setString(2, role);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
