USE Digital_Afterlife;

DROP TRIGGER IF EXISTS transfer_assets_trigger;
DROP TRIGGER IF EXISTS audit_user_registration;
DROP TRIGGER IF EXISTS audit_access_request_status;
DROP TRIGGER IF EXISTS notify_nominee_on_approval;

DELIMITER //

CREATE TRIGGER transfer_assets_trigger
    AFTER UPDATE ON USER
    FOR EACH ROW
BEGIN
    IF NEW.status = 'INACTIVE' THEN
        UPDATE DIGITAL_ASSET
        SET status = 'Pending Transfer'
        WHERE user_id = NEW.user_id;
    END IF;
END//

CREATE TRIGGER audit_user_registration
    AFTER INSERT ON USER
    FOR EACH ROW
BEGIN
    INSERT INTO AUDIT_LOG (actor_id, actor_role, action_type, entity_name, entity_id)
    VALUES (NEW.user_id, 'USER', 'REGISTER', 'USER', NEW.user_id);
END//

CREATE TRIGGER audit_access_request_status
    AFTER UPDATE ON ACCESS_REQUEST
    FOR EACH ROW
BEGIN
    IF OLD.request_status != NEW.request_status THEN
        INSERT INTO AUDIT_LOG (actor_id, actor_role, action_type, entity_name, entity_id)
        VALUES (NEW.nominee_id, 'SYSTEM', CONCAT('STATUS_CHANGE_TO_', NEW.request_status), 'ACCESS_REQUEST', NEW.request_id);
    END IF;
END//

CREATE TRIGGER notify_nominee_on_approval
    AFTER UPDATE ON ACCESS_REQUEST
    FOR EACH ROW
BEGIN
    IF NEW.request_status = 'Approved' AND (OLD.request_status IS NULL OR OLD.request_status != 'Approved') THEN
        INSERT INTO NOTIFICATION (recipient_id, message)
        VALUES (NEW.nominee_id, CONCAT('Your access request for asset ', NEW.asset_id, ' has been Approved.'));
    END IF;
END//

DELIMITER ;
