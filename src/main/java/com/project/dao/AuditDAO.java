package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.AuditLog;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AuditDAO {
    public List<AuditLog> getAllAuditLogs() {
        List<AuditLog> list = new ArrayList<>();
        String query = "SELECT * FROM AUDIT_LOG ORDER BY timestamp DESC";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                list.add(new AuditLog(
                        rs.getInt("log_id"),
                        rs.getInt("actor_id"),
                        rs.getString("actor_role"),
                        rs.getString("action_type"),
                        rs.getString("entity_name"),
                        rs.getInt("entity_id"),
                        rs.getTimestamp("timestamp")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
