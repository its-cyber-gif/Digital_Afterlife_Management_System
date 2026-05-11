package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.Nominee;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NomineeDAO {
    public int addNominee(Nominee nominee) {
        String query = "INSERT INTO NOMINEE (user_id, name, relationship, email, phone, date_of_birth, govt_id, gender) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

                ps.setInt(1, nominee.getUserId());
                ps.setString(2, nominee.getName());
                ps.setString(3, nominee.getRelationship());
                ps.setString(4, nominee.getEmail());
                ps.setString(5, nominee.getPhone());
                ps.setDate(6, nominee.getDateOfBirth());
                ps.setString(7, nominee.getGovtId());
                ps.setString(8, nominee.getGender());

                ps.executeUpdate();

                int generatedNomineeId = -1;
                ResultSet rs = ps.getGeneratedKeys();
                if(rs.next()) {
                    generatedNomineeId = rs.getInt(1);
                    String loginQuery = "INSERT INTO LOGIN (username, password, role, nominee_id) VALUES (?, ?, 'Nominee', ?)";
                    try (PreparedStatement lps = con.prepareStatement(loginQuery)) {
                        lps.setString(1, nominee.getUsername());
                        lps.setString(2, org.mindrot.jbcrypt.BCrypt.hashpw(nominee.getPassword(), org.mindrot.jbcrypt.BCrypt.gensalt(10)));
                        lps.setInt(3, generatedNomineeId);
                        lps.executeUpdate();
                    }
                }
                con.commit();
                System.out.println("Nominee Added Successfully!");
                return generatedNomineeId;
            } catch (SQLException e) {
                con.rollback();
                e.printStackTrace();
                return -1;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
    public List<Nominee> getAllNominees() {
        List<Nominee> list = new ArrayList<>();
        String query = "SELECT * FROM NOMINEE";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                Nominee nominee = new Nominee(
                        rs.getInt("nominee_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("relationship"),
                        null,
                        null,
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getDate("date_of_birth"),
                        rs.getString("govt_id"),
                        rs.getString("gender")
                );
                list.add(nominee);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public List<Nominee> getNomineesByUser(int userId) {
        List<Nominee> list = new ArrayList<>();
        String query = "SELECT * FROM NOMINEE WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Nominee nominee = new Nominee(
                        rs.getInt("nominee_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("relationship"),
                        null,
                        null,
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getDate("date_of_birth"),
                        rs.getString("govt_id"),
                        rs.getString("gender")
                );
                list.add(nominee);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public void updateNominee(int nomineeId, String name, String relationship) {
        String query = "UPDATE NOMINEE SET name = ?, relationship = ? WHERE nominee_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, relationship);
            ps.setInt(3, nomineeId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Nominee Updated Successfully!");
            } else {
                System.out.println("Nominee Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void deleteNominee(int nomineeId) {
        String query = "DELETE FROM NOMINEE WHERE nominee_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, nomineeId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Nominee Deleted Successfully!");
            } else {
                System.out.println("Nominee Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Nominee getNomineeById(int nomineeId) {
        String query = "SELECT n.*, l.username FROM NOMINEE n LEFT JOIN LOGIN l ON n.nominee_id = l.nominee_id AND l.role = 'Nominee' WHERE n.nominee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, nomineeId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Nominee(
                        rs.getInt("nominee_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("relationship"),
                        rs.getString("username"),
                        null,
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getDate("date_of_birth"),
                        rs.getString("govt_id"),
                        rs.getString("gender")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}
