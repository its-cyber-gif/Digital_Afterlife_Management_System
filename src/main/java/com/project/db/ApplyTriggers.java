package com.project.db;

import java.sql.Connection;
import java.sql.Statement;

public class ApplyTriggers {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement()) {

            System.out.println("Dropping old triggers...");
            stmt.execute("DROP TRIGGER IF EXISTS transfer_assets_trigger");
            stmt.execute("DROP TRIGGER IF EXISTS audit_user_registration");
            stmt.execute("DROP TRIGGER IF EXISTS audit_access_request_status");
            stmt.execute("DROP TRIGGER IF EXISTS notify_nominee_on_approval");

            System.out.println("Creating transfer_assets_trigger...");
            stmt.execute(
                "CREATE TRIGGER transfer_assets_trigger " +
                "AFTER UPDATE ON USER " +
                "FOR EACH ROW " +
                "BEGIN " +
                "    IF NEW.status = 'INACTIVE' THEN " +
                "        UPDATE DIGITAL_ASSET " +
                "        SET status = 'Pending Transfer' " +
                "        WHERE user_id = NEW.user_id; " +
                "    END IF; " +
                "END;"
            );

            System.out.println("Creating audit_user_registration...");
            stmt.execute(
                "CREATE TRIGGER audit_user_registration " +
                "AFTER INSERT ON USER " +
                "FOR EACH ROW " +
                "BEGIN " +
                "    INSERT INTO AUDIT_LOG (actor_id, actor_role, action_type, entity_name, entity_id) " +
                "    VALUES (NEW.user_id, 'USER', 'REGISTER', 'USER', NEW.user_id); " +
                "END;"
            );

            System.out.println("Creating audit_access_request_status...");
            stmt.execute(
                "CREATE TRIGGER audit_access_request_status " +
                "AFTER UPDATE ON ACCESS_REQUEST " +
                "FOR EACH ROW " +
                "BEGIN " +
                "    IF OLD.request_status != NEW.request_status THEN " +
                "        INSERT INTO AUDIT_LOG (actor_id, actor_role, action_type, entity_name, entity_id) " +
                "        VALUES (NEW.nominee_id, 'SYSTEM', CONCAT('STATUS_CHANGE_TO_', NEW.request_status), 'ACCESS_REQUEST', NEW.request_id); " +
                "    END IF; " +
                "END;"
            );

            System.out.println("Creating notify_nominee_on_approval...");
            stmt.execute(
                "CREATE TRIGGER notify_nominee_on_approval " +
                "AFTER UPDATE ON ACCESS_REQUEST " +
                "FOR EACH ROW " +
                "BEGIN " +
                "    IF NEW.request_status = 'Approved' AND (OLD.request_status IS NULL OR OLD.request_status != 'Approved') THEN " +
                "        INSERT INTO NOTIFICATION (recipient_id, message) " +
                "        VALUES (NEW.nominee_id, CONCAT('Your access request for asset ', NEW.asset_id, ' has been Approved.')); " +
                "    END IF; " +
                "END;"
            );

            System.out.println("✅ All triggers have been successfully created!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
