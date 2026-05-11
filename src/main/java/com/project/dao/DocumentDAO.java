package com.project.dao;

import com.project.db.DBConnection;
import com.project.model.Document;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DocumentDAO {

    public void addDocument(Document doc) {
        String query = "INSERT INTO DOCUMENT (nominee_id, document_type, verification_status, upload_date, document_path) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, doc.getNomineeId());
            ps.setString(2, doc.getDocumentType());
            ps.setString(3, doc.getVerificationStatus());
            ps.setDate(4, doc.getUploadDate());
            ps.setString(5, doc.getDocumentPath());
            
            int result = ps.executeUpdate();
            if (result > 0) {
                System.out.println("Document Uploaded Successfully!");
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Document> getAllDocuments() {
        List<Document> list = new ArrayList<>();
        String query = "SELECT * FROM DOCUMENT";
        
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {
             
            while (rs.next()) {
                list.add(new Document(
                    rs.getInt("document_id"),
                    rs.getInt("nominee_id"),
                    rs.getString("document_type"),
                    rs.getString("verification_status"),
                    rs.getDate("upload_date"),
                    rs.getString("document_path")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public List<Document> getDocumentsByNominee(int nomineeId) {
        List<Document> list = new ArrayList<>();
        String query = "SELECT * FROM DOCUMENT WHERE nominee_id = ?";
        
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setInt(1, nomineeId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                list.add(new Document(
                    rs.getInt("document_id"),
                    rs.getInt("nominee_id"),
                    rs.getString("document_type"),
                    rs.getString("verification_status"),
                    rs.getDate("upload_date"),
                    rs.getString("document_path")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public void updateDocumentStatus(int documentId, String status) {
        String query = "UPDATE DOCUMENT SET verification_status = ? WHERE document_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {
             
            ps.setString(1, status);
            ps.setInt(2, documentId);
            ps.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
