CREATE TABLE USER (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    date_of_birth DATE NOT NULL,
    PAN_Aadhaar_Passport_No VARCHAR(30) NOT NULL UNIQUE,
    email VARCHAR(100),
    phone VARCHAR(15),
    status VARCHAR(20) Default 'Active',
    gender VARCHAR(20),
    date_of_death DATE
);


CREATE TABLE DIGITAL_ASSET (
    asset_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    asset_type VARCHAR(50),
    provider_name VARCHAR(100),
    status VARCHAR(20) DEFAULT 'Active',
    file VARCHAR(255),
    unlock_delay_days INT,
    CONSTRAINT fk_asset_user
        FOREIGN KEY (user_id) REFERENCES USER(user_id)
            ON DELETE CASCADE
);


CREATE TABLE NOMINEE (
    nominee_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    name VARCHAR(100) NOT NULL,
    relationship VARCHAR(50),
    email VARCHAR(100),
    phone VARCHAR(15),
    date_of_birth DATE,
    govt_id VARCHAR(30),
    gender VARCHAR(20),
    CONSTRAINT fk_nominee_user
        FOREIGN KEY (user_id) REFERENCES USER(user_id)
            ON DELETE CASCADE
);


CREATE TABLE ACCESS_REQUEST (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    asset_id INT NOT NULL,
    nominee_id INT NOT NULL,
    request_date DATE,
    request_status VARCHAR(20),
    CONSTRAINT fk_request_asset
        FOREIGN KEY (asset_id) REFERENCES DIGITAL_ASSET(asset_id)
            ON DELETE CASCADE,
    CONSTRAINT fk_request_nominee
        FOREIGN KEY (nominee_id) REFERENCES NOMINEE(nominee_id)
            ON DELETE CASCADE
);


CREATE TABLE DEATH_VERIFICATION (
    verification_id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    verification_date DATE,
    verification_status VARCHAR(20),
    verified_by VARCHAR(100),
    CONSTRAINT fk_verification_user
        FOREIGN KEY (user_id) REFERENCES USER(user_id)
            ON DELETE CASCADE
);


CREATE TABLE DOCUMENT (
    document_id INT AUTO_INCREMENT PRIMARY KEY,
    nominee_id INT NOT NULL,
    document_type VARCHAR(50),
    verification_status VARCHAR(20),
    upload_date DATE,
    document_path VARCHAR(255),
    CONSTRAINT fk_document_nominee
        FOREIGN KEY (nominee_id) REFERENCES NOMINEE(nominee_id)
            ON DELETE CASCADE
);


CREATE TABLE ADMIN (
    admin_id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    role VARCHAR(50)
);


CREATE TABLE AUDIT_LOG (
    log_id INT AUTO_INCREMENT PRIMARY KEY,
    actor_id INT,
    actor_role VARCHAR(20),
    action_type VARCHAR(50),
    entity_name VARCHAR(50),
    entity_id INT,
    timestamp DATETIME DEFAULT CURRENT_TIMESTAMP
);


CREATE TABLE NOTIFICATION (
    notification_id INT AUTO_INCREMENT PRIMARY KEY,
    recipient_id INT NOT NULL,
    message VARCHAR(255) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    read_status VARCHAR(20) DEFAULT 'UNREAD',
    CONSTRAINT chk_notification_read_status
        CHECK (read_status IN ('READ', 'UNREAD'))
);



CREATE TABLE ASSET_NOMINEE (
    id INT AUTO_INCREMENT PRIMARY KEY,
    asset_id INT NOT NULL,
    nominee_id INT NOT NULL,
    CONSTRAINT fk_an_asset FOREIGN KEY (asset_id) REFERENCES DIGITAL_ASSET(asset_id) ON DELETE CASCADE,
    CONSTRAINT fk_an_nominee FOREIGN KEY (nominee_id) REFERENCES NOMINEE(nominee_id) ON DELETE CASCADE,
    UNIQUE(asset_id, nominee_id)
);

CREATE TABLE LOGIN (
    username VARCHAR(50) PRIMARY KEY,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL,
    user_id INT,
    admin_id INT,
    nominee_id INT,
    CONSTRAINT chk_login_role CHECK (role IN ('User', 'Admin', 'Nominee')),
    CONSTRAINT fk_login_user FOREIGN KEY (user_id) REFERENCES USER(user_id) ON DELETE CASCADE,
    CONSTRAINT fk_login_admin FOREIGN KEY (admin_id) REFERENCES ADMIN(admin_id) ON DELETE CASCADE,
    CONSTRAINT fk_login_nominee FOREIGN KEY (nominee_id) REFERENCES NOMINEE(nominee_id) ON DELETE CASCADE
);