package com.project.db;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestTriggers {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {

            System.out.println("\n--- Testing \"audit_user_registration\" Trigger ---");
            System.out.println("Inserting a fake test user into the database...");
            String fakePan = "TST" + System.currentTimeMillis(); 
            
            String insertUser = "INSERT INTO USER (name, date_of_birth, PAN_Aadhaar_Passport_No, email, phone, status) " +
                                "VALUES ('Trigger Tester', '2000-01-01', '" + fakePan + "', 'test@trigger.com', '1234567890', 'Active')";
                                
            stmt.executeUpdate(insertUser, Statement.RETURN_GENERATED_KEYS);
            int userId = -1;
            ResultSet rsKeys = stmt.getGeneratedKeys();
            if (rsKeys.next()) {
                userId = rsKeys.getInt(1);
            }
            System.out.println("Checking the AUDIT_LOG table to see if the trigger fired...");
            ResultSet rs = stmt.executeQuery("SELECT * FROM AUDIT_LOG WHERE entity_name = 'USER' AND entity_id = " + userId);
            
            boolean triggerFired = false;
            while(rs.next()) {
                triggerFired = true;
                System.out.println(" TRIGGER SUCCESS! We found a new log: ");
                System.out.println("  -> Action: " + rs.getString("action_type"));
                System.out.println("  -> Entity: " + rs.getString("entity_name"));
                System.out.println("  -> Timestamp: " + rs.getString("timestamp"));
            }
            
            if (!triggerFired) {
                System.out.println(" Trigger did not run or no audit log was found.");
            }

            System.out.println("\n(You can also manually verify by checking the AUDIT_LOG table in MySQL Workbench)");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
