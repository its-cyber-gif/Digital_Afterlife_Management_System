package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.DigitalAsset;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssetDAO {
    public void addAsset(DigitalAsset asset) {
        String query = "INSERT INTO DIGITAL_ASSET (user_id, asset_type, provider_name, status, file, unlock_delay_days) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, asset.getUserId());
            ps.setString(2, asset.getAssetType());
            ps.setString(3, asset.getProviderName());
            ps.setString(4, asset.getStatus());
            ps.setString(5, asset.getFile());
            if (asset.getUnlockDelayDays() != null) {
                ps.setInt(6, asset.getUnlockDelayDays());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.executeUpdate();
            System.out.println("Asset Added Successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public List<DigitalAsset> getAllAssets() {
        List<DigitalAsset> list = new ArrayList<>();
        String query = "SELECT * FROM DIGITAL_ASSET";

        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {
                DigitalAsset asset = new DigitalAsset(
                        rs.getInt("asset_id"),
                        rs.getInt("user_id"),
                        rs.getString("asset_type"),
                        rs.getString("provider_name"),
                        rs.getString("status"),
                        rs.getString("file"),
                        (Integer) rs.getObject("unlock_delay_days")
                );
                list.add(asset);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public List<DigitalAsset> getAssetsByUser(int userId) {
        List<DigitalAsset> list = new ArrayList<>();
        String query = "SELECT * FROM DIGITAL_ASSET WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                DigitalAsset asset = new DigitalAsset(
                        rs.getInt("asset_id"),
                        rs.getInt("user_id"),
                        rs.getString("asset_type"),
                        rs.getString("provider_name"),
                        rs.getString("status"),
                        rs.getString("file"),
                        (Integer) rs.getObject("unlock_delay_days")
                );
                list.add(asset);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
    public DigitalAsset getAssetById(int assetId) {
        DigitalAsset asset = null;
        String query = "SELECT * FROM DIGITAL_ASSET WHERE asset_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, assetId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                asset = new DigitalAsset(
                        rs.getInt("asset_id"),
                        rs.getInt("user_id"),
                        rs.getString("asset_type"),
                        rs.getString("provider_name"),
                        rs.getString("status"),
                        rs.getString("file"),
                        (Integer) rs.getObject("unlock_delay_days")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return asset;
    }
    public void updateAssetStatus(int assetId, String status) {
        String query = "UPDATE DIGITAL_ASSET SET status = ? WHERE asset_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, status);
            ps.setInt(2, assetId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Asset Status Updated!");
            } else {
                System.out.println("Asset Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    public void deleteAsset(int assetId) {
        String query = "DELETE FROM DIGITAL_ASSET WHERE asset_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, assetId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                System.out.println("Asset Deleted Successfully!");
            } else {
                System.out.println("Asset Not Found!");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
