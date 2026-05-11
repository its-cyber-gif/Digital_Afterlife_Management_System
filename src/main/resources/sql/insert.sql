USE Digital_Afterlife;

INSERT INTO USER (name, date_of_birth, PAN_Aadhaar_Passport_No, email, phone, status, gender, date_of_death) VALUES
    ('Luke Skywalker', '1977-05-25', 'GOV101', 'luke@jedi.com', '9800000001', 'ACTIVE', 'Male', NULL),
    ('Leia Organa', '1977-05-25', 'GOV102', 'leia@rebellion.org', '9800000002', 'ACTIVE', 'Female', NULL),
    ('Han Solo', '1977-05-25', 'GOV103', 'han@falcon.com', '9800000003', 'ACTIVE', 'Male', NULL),
    ('Darth Vader', '1977-05-25', 'GOV104', 'vader@empire.gov', '9800000004', 'INACTIVE', 'Male', '2026-04-01'),
    ('Yoda', '1096-05-25', 'GOV105', 'yoda@force.net', '9800000005', 'ACTIVE', 'Male', NULL),
    ('Obi-Wan Kenobi', '1977-05-25', 'GOV106', 'obi@jedi.com', '9800000006', 'INACTIVE', 'Male', '2026-04-02'),
    ('Chewbacca', '1977-05-25', 'GOV107', 'chewie@falcon.com', '9800000007', 'ACTIVE', 'Male', NULL),
    ('Lando Calrissian', '1980-05-21', 'GOV108', 'lando@cloudcity.com', '9800000008', 'ACTIVE', 'Male', NULL),
    ('Boba Fett', '1980-05-21', 'GOV109', 'boba@bounty.com', '9800000009', 'ACTIVE', 'Male', NULL),
    ('Padme Amidala', '1999-05-19', 'GOV110', 'padme@naboo.gov', '9800000010', 'INACTIVE', 'Female', '2026-04-03');

INSERT INTO ADMIN (name, role) VALUES
    ('Mon Mothma', 'SUPER_ADMIN'),
    ('Ackbar', 'SECURITY'),
    ('Mace Windu', 'LEGAL'),
    ('C-3PO', 'AUDIT'),
    ('R2-D2', 'TECH');

INSERT INTO DIGITAL_ASSET (user_id, asset_type, provider_name, status, file, unlock_delay_days) VALUES
(1, 'Schematics', 'Jedi Temple', 'Active', NULL, NULL),
(2, 'Plans', 'Rebellion', 'Active', NULL, NULL),
(3, 'Wallet', 'Coruscant Bank', 'Active', NULL, NULL),
(4, 'Blueprint', 'Death Star', 'Pending Transfer', NULL, 30),
(5, 'Holocron', 'Jedi Library', 'Active', NULL, 365),
(6, 'Message', 'Droid Storage', 'Pending Transfer', NULL, 0),
(10, 'Diary', 'Naboo Royal DB', 'Pending Transfer', NULL, 0);

INSERT INTO NOMINEE (user_id, name, relationship, email, phone, date_of_birth, govt_id, gender) VALUES
    (1, 'Grogu', 'Apprentice', 'grogu@jedi.com', '9800000021', '1977-05-25', 'GOV201', 'Male'),
    (2, 'Kylo Ren', 'Son', 'kylo@firstorder.gov', '9800000022', '2000-05-25', 'GOV202', 'Male'),
    (3, 'Chewbacca', 'Co-Pilot', 'chewie@falcon.com', '9800000007', '1977-05-25', 'GOV107', 'Male'),
    (4, 'Luke Skywalker', 'Son', 'luke@jedi.com', '9800000001', '1977-05-25', 'GOV101', 'Male'),
    (6, 'Luke Skywalker', 'Apprentice', 'luke@jedi.com', '9800000001', '1977-05-25', 'GOV101', 'Male'),
    (10, 'Leia Organa', 'Daughter', 'leia@rebellion.org', '9800000002', '1977-05-25', 'GOV102', 'Female');

INSERT INTO ASSET_NOMINEE (asset_id, nominee_id) VALUES
    (1, 1),
    (2, 2),
    (3, 3),
    (4, 4),
    (6, 5),
    (7, 6);

INSERT INTO ACCESS_REQUEST (asset_id, nominee_id, request_date, request_status) VALUES
    (1, 1, '2026-04-01', 'Pending'),
    (2, 2, '2026-04-02', 'Rejected'),
    (3, 3, '2026-04-03', 'Approved'),
    (4, 4, '2026-04-04', 'Pending');

INSERT INTO DEATH_VERIFICATION (user_id, verification_date, verification_status, verified_by) VALUES
    (4, '2026-04-01', 'VERIFIED', 'Endor Central'),
    (6, '2026-04-02', 'VERIFIED', 'Death Star Admin'),
    (10, '2026-04-03', 'VERIFIED', 'Naboo Med');

INSERT INTO DOCUMENT (nominee_id, document_type, verification_status, upload_date, document_path) VALUES
    (4, 'Identity Proof', 'Verified', '2026-04-05', 'docs/luke_id.pdf'),
    (4, 'Death Certificate', 'Verified', '2026-04-05', 'docs/vader_death.pdf'),
    (5, 'Death Certificate', 'Pending', '2026-04-06', 'docs/obi_death.pdf'),
    (6, 'Identity Proof (Reference)', 'User Uploaded', '2026-04-07', 'docs/leia_id_reference.pdf');

INSERT INTO NOTIFICATION (recipient_id, message, read_status) VALUES
    (1, 'The Force will be with you, always.', 'UNREAD'),
    (2, 'Access denied.', 'READ');

INSERT INTO AUDIT_LOG (actor_id, actor_role, action_type, entity_name, entity_id) VALUES
    (1, 'USER', 'LOGIN', 'SYSTEM', 1),
    (4, 'SYSTEM', 'AUTO_LOCK', 'DIGITAL_ASSET', 4);

INSERT INTO LOGIN (username, password, role, user_id, admin_id, nominee_id) VALUES
    ('luke', '$2a$10$.S6mS8ipNExyoWVAK2/gRez3Cje4n6USM8WjJNJ5N93u7pN2kA.8m', 'User', 1, NULL, NULL),
    ('leia', '$2a$10$HRcvv/Fnwq7BFoo9e.A9oeV0EU.EELzCAuv4UOnk/cZxJ4L4ByYc6', 'User', 2, NULL, NULL),
    ('han', '$2a$10$U9ud8YyXYtQlOlw12O5aVOJnxwGZox2xV1FQl7JLvkyuztP3Unpia', 'User', 3, NULL, NULL),
    ('vader', '$2a$10$YhUpm3cm4rnkygWB6i1o0esYkPb17iGpIioyaTQ3pPQqvnSyKE6wW', 'User', 4, NULL, NULL),
    ('yoda', '$2a$10$xP/y7Gg0nSQ5Gp9SYzfNcezhjvuA/0bGMAI4foWqKPZGWQoEs4NUq', 'User', 5, NULL, NULL),
    ('obi', '$2a$10$FRM8zrdMWaFLJvXiDqupKORHzkQwRrw04XCmHXBbZ16/tEu66WO.6', 'User', 6, NULL, NULL),
    ('chewie', '$2a$10$mBGD9IgRFeQZ2A3R3ZrXMuhK3ynjkiAntCnE2X1CeG5RrSZhWhN/y', 'User', 7, NULL, NULL),
    ('lando', '$2a$10$y6sr3NlfF72AK40By9bR2es3TibdfoboLzi9RimfQaQjVSqallGJm', 'User', 8, NULL, NULL),
    ('boba', '$2a$10$FNCC8p6eOS/.h17B7p3dz.hoqjTCILrj52jSCg5kLq3p/y2b7eRIW', 'User', 9, NULL, NULL),
    ('padme', '$2a$10$CcQ11UYTnyjNXYe.TDyD3egbdaLL2P8/Bfj4kvx0GTOilcROHhcx.', 'User', 10, NULL, NULL),
    
    ('mon', '$2a$10$fbr3SEWj2cnLG9mJ.duoEu4nF779M.sIZxM6iMKYIt0Rtdk3RR0sS', 'Admin', NULL, 1, NULL),
    ('ackbar', '$2a$10$qmiQJsINAfTfr.m8/OUVGe8bDIjvqhljzLmnjhgZyXKwSAEjxwv3q', 'Admin', NULL, 2, NULL),
    ('windu', '$2a$10$fY8pRKM4UdlO9G4TU8S1u.jsnuwzZGLsTZKj0h1ubzVXKqV4ttRjq', 'Admin', NULL, 3, NULL),
    
    ('grogu', '$2a$10$cPa47cnH9K0lP5niLcKb.uV9JJcU8QkkCBjwZbbzbXpnwoeVWgm1a', 'Nominee', NULL, NULL, 1),
    ('kylo', '$2a$10$xGYOAo.5KKfL2x6nXGm/G.PRyWZXgp0m5lHRGk7PLVYiMFMW13Uam', 'Nominee', NULL, NULL, 2),
    ('chewbacca_nom', '$2a$10$KGS4/IwbE1eDAHjq2wm8B.ENeNb9Wk.NBMUBnjlv1l55PZ8mg.xpq', 'Nominee', NULL, NULL, 3),
    ('luke_son', '$2a$10$0GNGOmbTJczrqliNit/S3ul3i/vy8jk3O8PTrlm1G3T.dxWt7DSla', 'Nominee', NULL, NULL, 4),
    ('luke_appr', '$2a$10$NU4wc0r7P9jgo6/oMI.R1e0/ibUjKuvDc6ToVOh7VTkvknwvQ1REe', 'Nominee', NULL, NULL, 5),
    ('leia_nom', '$2a$10$hGwplwGdgzyjaS2s6.xLpea7TMLu4f5kS9RWHDgA/BG6OUbzAgfp2', 'Nominee', NULL, NULL, 6);
