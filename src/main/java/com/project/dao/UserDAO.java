package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public boolean addUser(User user) {
        String query = "INSERT INTO USER (name, date_of_birth, PAN_Aadhaar_Passport_No, email, phone, status, gender, date_of_death) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, user.getName());
                ps.setDate(2, user.getDateOfBirth());
                ps.setString(3, user.getPanAadhaarPassportNo());
                ps.setString(4, user.getEmail());
                ps.setString(5, user.getPhone());
                ps.setString(6, user.getStatus());
                ps.setString(7, user.getGender());
                ps.setDate(8, user.getDateOfDeath());

                ps.executeUpdate();
                
                ResultSet rs = ps.getGeneratedKeys();
                if(rs.next()) {
                    int userId = rs.getInt(1);
                    String loginQuery = "INSERT INTO LOGIN (username, password, role, user_id) VALUES (?, ?, 'User', ?)";
                    try (PreparedStatement lps = con.prepareStatement(loginQuery)) {
                        lps.setString(1, user.getUsername());
                        lps.setString(2, org.mindrot.jbcrypt.BCrypt.hashpw(user.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt(10)));
                        lps.setInt(3, userId);
                        lps.executeUpdate();
                    }
                }
                con.commit();
                System.out.println("User Added Successfully!");
                return true;

            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String query = "SELECT u.*, l.username FROM USER u LEFT JOIN LOGIN l ON u.user_id = l.user_id AND l.role = 'User'";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                User user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getDate("date_of_birth"),
                        rs.getString("PAN_Aadhaar_Passport_No"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        rs.getString("username"),
                        null,
                        rs.getString("gender"),
                        rs.getDate("date_of_death")
                );
                list.add(user);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public User getUserById(int userId) {
        String query = "SELECT u.*, l.username FROM USER u LEFT JOIN LOGIN l ON u.user_id = l.user_id AND l.role = 'User' WHERE u.user_id = ?";
        User user = null;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                user = new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getDate("date_of_birth"),
                        rs.getString("PAN_Aadhaar_Passport_No"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        rs.getString("username"),
                        null,
                        rs.getString("gender"),
                        rs.getDate("date_of_death")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return user;
    }
    public void updateUser(int userId, String email, String phone, String status) {
        String query = "UPDATE USER SET email = ?, phone = ?, status = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, email);
            ps.setString(2, phone);
            ps.setString(3, status);
            ps.setInt(4, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("User Updated Successfully!");
            } else {
                System.out.println("User Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void deleteUser(int userId) {
        String query = "DELETE FROM USER WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("User Deleted Successfully!");
            } else {
                System.out.println("User Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void updateUserStatus(int userId, String status) {
        String query = "UPDATE USER SET status = ? WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("User Status Updated Successfully!");
            } else {
                System.out.println("User Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateUserDateOfDeath(int userId, Date dateOfDeath) {
        String query = "UPDATE USER SET date_of_death = ? WHERE user_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setDate(1, dateOfDeath);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("User Date of Death Updated Successfully!");
            } else {
                System.out.println("User Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}