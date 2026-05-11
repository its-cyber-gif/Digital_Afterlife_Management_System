package com.project.dao;

import com.project.db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssetNomineeDAO {

    public boolean assignNomineeToAsset(int assetId, int nomineeId) {
        String query = "INSERT IGNORE INTO ASSET_NOMINEE (asset_id, nominee_id) VALUES (?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, assetId);
            ps.setInt(2, nomineeId);
            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Assigned Nominee to Asset Successfully!");
                return true;
            } else {
                System.out.println("Nominee is already assigned to this asset.");
                return false;
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public List<Integer> getNomineeIdsByAsset(int assetId) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT nominee_id FROM ASSET_NOMINEE WHERE asset_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, assetId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                list.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean isAssigned(int assetId, int nomineeId) {
        String query = "SELECT 1 FROM ASSET_NOMINEE WHERE asset_id = ? AND nominee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, assetId);
            ps.setInt(2, nomineeId);
            ResultSet rs = ps.executeQuery();
            
            return rs.next();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Integer> getAssetIdsByNominee(int nomineeId) {
        List<Integer> list = new ArrayList<>();
        String query = "SELECT asset_id FROM ASSET_NOMINEE WHERE nominee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
            ps.setInt(1, nomineeId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                list.add(rs.getInt(1));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }
}
