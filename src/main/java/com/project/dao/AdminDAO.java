package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.Admin;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO {

    public void addAdmin(Admin admin) {
        String query = "INSERT INTO ADMIN (name, role) VALUES (?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, admin.getName());
            ps.setString(2, admin.getRole());

            ps.executeUpdate();
            
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next()) {
                int adminId = rs.getInt(1);
                String loginQuery = "INSERT INTO LOGIN (username, password, role, admin_id) VALUES (?, ?, 'Admin', ?)";
                try (PreparedStatement lps = con.prepareStatement(loginQuery)) {
                    lps.setString(1, admin.getUsername());
                    lps.setString(2, admin.getPassword());
                    lps.setInt(3, adminId);
                    lps.executeUpdate();
                }
            }
            System.out.println("Admin Added Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Admin> getAllAdmins() {
        List<Admin> list = new ArrayList<>();
        String query = "SELECT * FROM ADMIN";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Admin admin = new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("name"),
                        rs.getString("role"),
                        null,
                        null
                );
                list.add(admin);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public Admin getAdminById(int adminId) {
        String query = "SELECT a.*, l.username FROM ADMIN a LEFT JOIN LOGIN l ON a.admin_id = l.admin_id AND l.role = 'Admin' WHERE a.admin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, adminId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Admin(
                        rs.getInt("admin_id"),
                        rs.getString("name"),
                        rs.getString("role"),
                        rs.getString("username"),
                        null
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public int getAdminCount() {
        String query = "SELECT COUNT(*) FROM ADMIN";
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    public boolean deleteAdmin(int adminId) {
        if (getAdminCount() <= 1) {
            System.out.println("Cannot delete the last admin.");
            return false;
        }
        String query = "DELETE FROM ADMIN WHERE admin_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, adminId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
