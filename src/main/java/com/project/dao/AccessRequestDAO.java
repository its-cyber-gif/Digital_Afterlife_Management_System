package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.AccessRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccessRequestDAO {
    public void addRequest(AccessRequest request) {
        String query = "INSERT INTO ACCESS_REQUEST (asset_id, nominee_id, request_date, request_status) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, request.getAssetId());
            ps.setInt(2, request.getNomineeId());
            ps.setDate(3, request.getRequestDate());
            ps.setString(4, request.getRequestStatus());

            ps.executeUpdate();
            System.out.println("Access Request Added Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<AccessRequest> getAllRequests() {
        List<AccessRequest> list = new ArrayList<>();
        String query = "SELECT * FROM ACCESS_REQUEST";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                AccessRequest ar = new AccessRequest(
                        rs.getInt("request_id"),
                        rs.getInt("asset_id"),
                        rs.getInt("nominee_id"),
                        rs.getDate("request_date"),
                        rs.getString("request_status")
                );
                list.add(ar);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public List<AccessRequest> getRequestsByNominee(int nomineeId) {
        List<AccessRequest> list = new ArrayList<>();
        String query = "SELECT * FROM ACCESS_REQUEST WHERE nominee_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, nomineeId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AccessRequest ar = new AccessRequest(
                        rs.getInt("request_id"),
                        rs.getInt("asset_id"),
                        rs.getInt("nominee_id"),
                        rs.getDate("request_date"),
                        rs.getString("request_status")
                );
                list.add(ar);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public void updateRequestStatus(int requestId, String status) {
        String query = "UPDATE ACCESS_REQUEST SET request_status = ? WHERE request_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, requestId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Request Status Updated!");
            } else {
                System.out.println("Request Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void deleteRequest(int requestId) {
        String query = "DELETE FROM ACCESS_REQUEST WHERE request_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, requestId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Request Deleted Successfully!");
            } else {
                System.out.println("Request Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
