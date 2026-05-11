package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {
    public List<Notification> getNotificationsByRecipient(int recipientId) {
        List<Notification> list = new ArrayList<>();
        String query = "SELECT * FROM NOTIFICATION WHERE recipient_id = ? ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, recipientId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Notification(
                        rs.getInt("notification_id"),
                        rs.getInt("recipient_id"),
                        rs.getString("message"),
                        rs.getTimestamp("created_at"),
                        rs.getString("read_status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
