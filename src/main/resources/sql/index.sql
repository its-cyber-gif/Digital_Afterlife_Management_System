CREATE INDEX idx_user_email ON USER(email);
CREATE INDEX idx_user_status ON USER(status);

CREATE INDEX idx_asset_user ON DIGITAL_ASSET(user_id);
CREATE INDEX idx_asset_type ON DIGITAL_ASSET(asset_type);
CREATE INDEX idx_asset_status ON DIGITAL_ASSET(status);

CREATE INDEX idx_nominee_user ON NOMINEE(user_id);

CREATE INDEX idx_request_asset ON ACCESS_REQUEST(asset_id);
CREATE INDEX idx_request_nominee ON ACCESS_REQUEST(nominee_id);
CREATE INDEX idx_request_status ON ACCESS_REQUEST(request_status);

CREATE INDEX idx_verification_user ON DEATH_VERIFICATION(user_id);
CREATE INDEX idx_verification_status ON DEATH_VERIFICATION(verification_status);

CREATE INDEX idx_document_nominee ON DOCUMENT(nominee_id);
CREATE INDEX idx_document_status ON DOCUMENT(verification_status);

CREATE INDEX idx_audit_actor ON AUDIT_LOG(actor_id, actor_role);
CREATE INDEX idx_audit_entity ON AUDIT_LOG(entity_name, entity_id);

CREATE INDEX idx_notification_recipient ON NOTIFICATION(recipient_id);
CREATE INDEX idx_notification_status ON NOTIFICATION(read_status);
