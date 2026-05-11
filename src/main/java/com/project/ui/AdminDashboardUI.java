package com.project.ui;

import com.project.dao.AccessRequestDAO;
import com.project.dao.AssetDAO;
import com.project.dao.AssetNomineeDAO;
import com.project.dao.DocumentDAO;
import com.project.model.AccessRequest;
import com.project.model.DigitalAsset;
import com.project.model.Document;
import com.project.dao.AuditDAO;
import com.project.dao.UserDAO;
import com.project.model.AuditLog;
import com.project.model.User;
import com.project.dao.AdminDAO;
import com.project.dao.AuthDAO;
import com.project.model.Admin;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class AdminDashboardUI extends JFrame {

    private AccessRequestDAO requestDAO = new AccessRequestDAO();
    private AssetDAO assetDAO = new AssetDAO();
    private DocumentDAO documentDAO = new DocumentDAO();
    private AssetNomineeDAO assetNomineeDAO = new AssetNomineeDAO();
    private UserDAO userDAO = new UserDAO();
    private AuditDAO auditDAO = new AuditDAO();
    private AdminDAO adminDAO = new AdminDAO();
    private AuthDAO authDAO = new AuthDAO();
    private int adminId;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private JPanel requestsContainer;
    private JPanel documentsContainer;
    private JPanel usersContainer;
    private JPanel auditLogsContainer;
    private JTextField searchField;

    private JButton activeButton;
    private java.util.List<JButton> navButtons = new java.util.ArrayList<>();

    public AdminDashboardUI(int adminId) {
        this.adminId = adminId;
        setTitle("Admin Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        Color sidebarBg = Color.decode("#1E232B");
        Color contentBg = Color.decode("#F4F6F9");
        Color sidebarText = Color.decode("#A0A5AA");

        JPanel main = new JPanel(new BorderLayout());

        // --- SIDEBAR ---
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(sidebarBg);
        sidebar.setPreferredSize(new Dimension(250, 0));

        // Profile Area
        JPanel profileArea = new JPanel();
        profileArea.setLayout(new BoxLayout(profileArea, BoxLayout.Y_AXIS));
        profileArea.setBackground(sidebarBg);
        profileArea.setBorder(new EmptyBorder(40, 20, 40, 20));

        Admin currentAdmin = adminDAO.getAdminById(this.adminId);
        String dynamicName = currentAdmin != null ? currentAdmin.getName() : "System Admin";
        String dynamicUser = currentAdmin != null ? currentAdmin.getUsername() : "admin";

        JLabel nameLabel = new JLabel(dynamicName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel(dynamicUser);
        usernameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        usernameLabel.setForeground(sidebarText);
        usernameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconLabel = new JLabel(createProfileIcon());
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        profileArea.add(iconLabel);
        profileArea.add(Box.createVerticalStrut(15));
        profileArea.add(nameLabel);
        profileArea.add(Box.createVerticalStrut(5));
        profileArea.add(usernameLabel);

        sidebar.add(profileArea);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(contentBg);

        // Sidebar Navigation
        JButton btnAccount = createNavButton("My Account", "account");
        JButton btnRequests = createNavButton("Access Requests", "requests");
        JButton btnDocs = createNavButton("Nominee Documents", "documents");
        JButton btnUsers = createNavButton("User Management", "users");
        JButton btnAudit = createNavButton("Audit Logs", "audit");

        sidebar.add(btnAccount);
        sidebar.add(btnRequests);
        sidebar.add(btnDocs);
        sidebar.add(btnUsers);
        sidebar.add(btnAudit);

        setActiveButton(btnAccount);

        sidebar.add(Box.createVerticalGlue()); // Push logout to bottom

        JButton logoutBtn = createNavButton("Logout", null);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginUI();
        });
        sidebar.add(logoutBtn);
        sidebar.add(Box.createVerticalStrut(20));

        // --- CONTENT AREA ---
        
        // 0. Account Card
        JPanel accountCard = createCardPanel("My Profile", contentBg);
        JPanel accountContainer = new JPanel();
        accountContainer.setLayout(new BoxLayout(accountContainer, BoxLayout.Y_AXIS));
        accountContainer.setBackground(contentBg);
        accountContainer.setBorder(new EmptyBorder(10, 20, 20, 20));

        // Profile Header Card
        JPanel headerContent = new JPanel();
        headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.X_AXIS));
        headerContent.setBackground(Color.WHITE);
        
        JLabel iconLbl = new JLabel(createProfileIcon());
        
        JPanel namePanel = new JPanel();
        namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
        namePanel.setBackground(Color.WHITE);
        namePanel.setBorder(new EmptyBorder(0, 20, 0, 0));
        
        JLabel topName = new JLabel(currentAdmin != null ? currentAdmin.getName() : "System Administrator");
        topName.setFont(new Font("Segoe UI", Font.BOLD, 22));
        topName.setForeground(Color.decode("#111827"));
        
        JLabel topRole = new JLabel("Admin Account");
        topRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topRole.setForeground(Color.decode("#6B7280"));

        namePanel.add(topName);
        namePanel.add(Box.createVerticalStrut(5));
        namePanel.add(topRole);
        
        headerContent.add(iconLbl);
        headerContent.add(namePanel);
        headerContent.add(Box.createHorizontalGlue());
        
        JPanel profileHeaderCard = createModernSection(null, headerContent);
        
        // Personal Information Card
        JPanel infoGrid = new JPanel(new GridLayout(0, 2, 40, 30));
        infoGrid.setBackground(Color.WHITE);
        infoGrid.setBorder(new EmptyBorder(10, 0, 0, 0));

        infoGrid.add(createInfoField("Name", currentAdmin != null ? currentAdmin.getName() : "System Administrator"));
        infoGrid.add(createInfoField("Username", currentAdmin != null ? currentAdmin.getUsername() : "N/A"));
        infoGrid.add(createInfoField("Role", currentAdmin != null ? currentAdmin.getRole() : "Admin"));
        infoGrid.add(createInfoField("Account Status", "ACTIVE"));
        
        JPanel personalInfoCard = createModernSection("Personal information", infoGrid);

        // Security Actions Card
        JPanel actionContent = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        actionContent.setBackground(Color.WHITE);

        JButton btnChangePass = new JButton("Change Password");
        btnChangePass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnChangePass.setBackground(Color.decode("#F4B400"));
        btnChangePass.setForeground(Color.WHITE);
        btnChangePass.setFocusPainted(false);
        btnChangePass.addActionListener(e -> showChangePasswordDialog());

        JButton btnDeleteAcc = new JButton("Delete Account");
        btnDeleteAcc.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDeleteAcc.setBackground(Color.decode("#DB4437"));
        btnDeleteAcc.setForeground(Color.WHITE);
        btnDeleteAcc.setFocusPainted(false);
        btnDeleteAcc.addActionListener(e -> showDeleteAccountDialog());

        actionContent.add(btnChangePass);
        actionContent.add(btnDeleteAcc);

        JPanel securityCard = createModernSection("Account Security", actionContent);

        accountContainer.add(profileHeaderCard);
        accountContainer.add(Box.createVerticalStrut(20));
        accountContainer.add(personalInfoCard);
        accountContainer.add(Box.createVerticalStrut(20));
        accountContainer.add(securityCard);
        
        JScrollPane accountScroll = new JScrollPane(accountContainer);
        accountScroll.setBorder(BorderFactory.createEmptyBorder());
        accountScroll.getVerticalScrollBar().setUnitIncrement(16);
        accountScroll.setOpaque(false);
        accountScroll.getViewport().setOpaque(false);
        
        accountCard.add(accountScroll, BorderLayout.CENTER);
        contentPanel.add(accountCard, "account");

        // 1. Requests Card
        JPanel requestsCard = createCardPanel("Access Requests", contentBg);
        requestsContainer = new JPanel();
        requestsContainer.setLayout(new BoxLayout(requestsContainer, BoxLayout.Y_AXIS));
        requestsContainer.setBackground(contentBg);
        JScrollPane requestsScroll = new JScrollPane(requestsContainer);
        requestsScroll.setBorder(BorderFactory.createEmptyBorder());
        requestsScroll.getVerticalScrollBar().setUnitIncrement(16);
        requestsCard.add(requestsScroll, BorderLayout.CENTER);
        contentPanel.add(requestsCard, "requests");

        // 2. Documents Card
        JPanel documentsCard = createCardPanel("Nominee Documents", contentBg);
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(contentBg);
        searchField = new JTextField(20);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        JButton searchBtn = new JButton("Search by Nominee ID");
        searchBtn.setBackground(Color.decode("#1A73E8"));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setFocusPainted(false);
        JButton clearBtn = new JButton("Clear");
        clearBtn.setFocusPainted(false);
        
        searchPanel.add(new JLabel("Nominee ID:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        documentsContainer = new JPanel();
        documentsContainer.setLayout(new BoxLayout(documentsContainer, BoxLayout.Y_AXIS));
        documentsContainer.setBackground(contentBg);
        JScrollPane documentsScroll = new JScrollPane(documentsContainer);
        documentsScroll.setBorder(BorderFactory.createEmptyBorder());
        documentsScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        documentsCard.add(searchPanel, BorderLayout.NORTH);
        documentsCard.add(documentsScroll, BorderLayout.CENTER);
        contentPanel.add(documentsCard, "documents");

        // 3. Users Card
        JPanel usersCard = createCardPanel("User Management", contentBg);
        usersContainer = new JPanel();
        usersContainer.setLayout(new BoxLayout(usersContainer, BoxLayout.Y_AXIS));
        usersContainer.setBackground(contentBg);
        JScrollPane usersScroll = new JScrollPane(usersContainer);
        usersScroll.setBorder(BorderFactory.createEmptyBorder());
        usersScroll.getVerticalScrollBar().setUnitIncrement(16);
        usersCard.add(usersScroll, BorderLayout.CENTER);
        contentPanel.add(usersCard, "users");

        // 4. Audit Logs Card
        JPanel auditCard = createCardPanel("Audit Logs", contentBg);
        auditLogsContainer = new JPanel();
        auditLogsContainer.setLayout(new BoxLayout(auditLogsContainer, BoxLayout.Y_AXIS));
        auditLogsContainer.setBackground(contentBg);
        JScrollPane auditScroll = new JScrollPane(auditLogsContainer);
        auditScroll.setBorder(BorderFactory.createEmptyBorder());
        auditScroll.getVerticalScrollBar().setUnitIncrement(16);
        auditCard.add(auditScroll, BorderLayout.CENTER);
        contentPanel.add(auditCard, "audit");

        main.add(sidebar, BorderLayout.WEST);
        main.add(contentPanel, BorderLayout.CENTER);

        add(main);

        loadRequests();
        loadDocuments();
        loadUsers();
        loadAuditLogs();

        searchBtn.addActionListener(e -> loadDocuments());
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadDocuments();
        });

        setVisible(true);
    }

    private Icon createProfileIcon() {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.decode("#2B303B"));
                g2.fillOval(x, y, getIconWidth(), getIconHeight());
                g2.setColor(Color.decode("#A0A5AA"));
                int head = 24;
                g2.fillOval(x + (getIconWidth() - head) / 2, y + 12, head, head);
                g2.fillArc(x + 10, y + 40, getIconWidth() - 20, 35, 0, 180);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 64;
            }

            @Override
            public int getIconHeight() {
                return 64;
            }
        };
    }

    private boolean isButtonActive(JButton btn) {
        return btn == activeButton;
    }

    private void setActiveButton(JButton btn) {
        activeButton = btn;
        for (JButton b : navButtons) {
            if (b == btn) {
                b.setBackground(Color.decode("#2B303B")); 
                b.setForeground(Color.WHITE);
                b.setBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, Color.decode("#1A73E8")));
            } else {
                b.setBackground(Color.decode("#1E232B"));
                b.setForeground(Color.decode("#A0A5AA"));
                b.setBorder(new EmptyBorder(0, 4, 0, 0));
            }
        }
    }

    private JButton createNavButton(String text, String cardName) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        Color defaultFg = (cardName == null) ? Color.decode("#E74C3C") : Color.decode("#A0A5AA");
        btn.setForeground(defaultFg);
        btn.setBackground(Color.decode("#1E232B"));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setMaximumSize(new Dimension(250, 45));
        btn.setPreferredSize(new Dimension(250, 45));
        btn.setBorder(new EmptyBorder(0, 4, 0, 0));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (cardName != null) {
            navButtons.add(btn);
        }

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (cardName != null && isButtonActive(btn)) return;
                btn.setBackground(Color.decode("#2B303B"));
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (cardName != null && isButtonActive(btn)) return;
                btn.setBackground(Color.decode("#1E232B"));
                btn.setForeground(defaultFg);
            }
        });

        if (cardName != null) {
            btn.addActionListener(e -> {
                cardLayout.show(contentPanel, cardName);
                setActiveButton(btn);
            });
        }

        return btn;
    }

    private JPanel createCardPanel(String title, Color bg) {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(bg);
        panel.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel header = new JLabel(title);
        header.setFont(new Font("Segoe UI", Font.BOLD, 28));
        header.setForeground(Color.decode("#333333"));
        header.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(header, BorderLayout.NORTH);

        return panel;
    }

    private void loadRequests() {
        requestsContainer.removeAll();
        List<AccessRequest> list = requestDAO.getAllRequests();

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No pending access requests.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            requestsContainer.add(Box.createVerticalStrut(20));
            requestsContainer.add(empty);
        } else {
            for (AccessRequest r : list) {
                requestsContainer.add(createRequestCard(r));
                requestsContainer.add(Box.createVerticalStrut(10));
            }
        }
        requestsContainer.revalidate();
        requestsContainer.repaint();
    }

    private JPanel createRequestCard(AccessRequest r) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E0E0E0"), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("Request ID: " + r.getRequestId() + " | Nominee ID: " + r.getNomineeId());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        DigitalAsset asset = assetDAO.getAssetById(r.getAssetId());
        String assetDetails = "Asset ID: " + r.getAssetId();
        if (asset != null) {
            assetDetails += " | Type: " + asset.getAssetType() + " | Provider: " + asset.getProviderName();
        }
        JLabel assetLabel = new JLabel(assetDetails);
        assetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        assetLabel.setForeground(Color.DARK_GRAY);

        JLabel statusLabel = new JLabel("Status: " + r.getRequestStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        infoPanel.add(titleLabel);
        infoPanel.add(assetLabel);
        infoPanel.add(statusLabel);
        card.add(infoPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.WHITE);

        if ("Pending".equalsIgnoreCase(r.getRequestStatus())) {
            JButton approveBtn = new JButton("Approve");
            approveBtn.setBackground(Color.decode("#28A745"));
            approveBtn.setForeground(Color.WHITE);
            approveBtn.setFocusPainted(false);
            
            JButton rejectBtn = new JButton("Reject");
            rejectBtn.setBackground(Color.decode("#DC3545"));
            rejectBtn.setForeground(Color.WHITE);
            rejectBtn.setFocusPainted(false);

            approveBtn.addActionListener(e -> {
                DigitalAsset reqAsset = assetDAO.getAssetById(r.getAssetId());
                User assetOwner = userDAO.getUserById(reqAsset.getUserId());
                if (assetOwner == null || assetOwner.getDateOfDeath() == null) {
                    JOptionPane.showMessageDialog(this, "Cannot approve: Owner is not marked as deceased (no date of death available).", "Blocked", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                List<Document> nomineeDocs = documentDAO.getDocumentsByNominee(r.getNomineeId());
                boolean hasVerifiedID = false;
                boolean hasVerifiedDeathCert = false;
                for (Document d : nomineeDocs) {
                    if ("Verified".equalsIgnoreCase(d.getVerificationStatus())) {
                        if ("Death Certificate".equalsIgnoreCase(d.getDocumentType())) {
                            hasVerifiedDeathCert = true;
                        } else {
                            hasVerifiedID = true;
                        }
                    }
                }
                if (!hasVerifiedID || !hasVerifiedDeathCert) {
                    JOptionPane.showMessageDialog(this, "Cannot approve: Nominee must have a verified Identity Proof AND a verified Death Certificate.", "Blocked", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                Date currentDate = new Date(System.currentTimeMillis());
                if (reqAsset.getUnlockDelayDays() != null && reqAsset.getUnlockDelayDays() > 0) {
                    long delayMillis = reqAsset.getUnlockDelayDays() * 24L * 60L * 60L * 1000L;
                    Date unlockTime = new Date(assetOwner.getDateOfDeath().getTime() + delayMillis);
                    if (unlockTime.after(currentDate)) {
                        JOptionPane.showMessageDialog(this, "Cannot approve: Unlock delay (" + reqAsset.getUnlockDelayDays() + " days postmortem) has not yet passed. Unlocks on: " + unlockTime, "Blocked", JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                }
                if (!assetNomineeDAO.isAssigned(r.getAssetId(), r.getNomineeId())) {
                    JOptionPane.showMessageDialog(this, "Cannot approve: This nominee was never assigned to this asset by the owner.", "Blocked", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                requestDAO.updateRequestStatus(r.getRequestId(), "Approved");
                assetDAO.updateAssetStatus(r.getAssetId(), "Released");
                loadRequests();
            });
            
            rejectBtn.addActionListener(e -> {
                requestDAO.updateRequestStatus(r.getRequestId(), "Rejected");
                loadRequests();
            });

            actionPanel.add(approveBtn);
            actionPanel.add(rejectBtn);
        } else {
            if ("Approved".equalsIgnoreCase(r.getRequestStatus())) {
                statusLabel.setForeground(Color.decode("#0F9D58"));
            } else {
                statusLabel.setForeground(Color.decode("#DB4437"));
            }
        }
        
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }

    private void loadDocuments() {
        documentsContainer.removeAll();
        
        List<Document> list;
        String query = searchField != null ? searchField.getText().trim() : "";
        if (query.isEmpty()) {
            list = documentDAO.getAllDocuments();
        } else {
            try {
                int nid = Integer.parseInt(query);
                list = documentDAO.getDocumentsByNominee(nid);
            } catch (NumberFormatException e) {
                list = documentDAO.getAllDocuments();
            }
        }

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No documents uploaded yet.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            documentsContainer.add(Box.createVerticalStrut(20));
            documentsContainer.add(empty);
        } else {
            java.util.Map<Integer, List<Document>> groupedDocs = new java.util.HashMap<>();
            for (Document d : list) {
                groupedDocs.computeIfAbsent(d.getNomineeId(), k -> new java.util.ArrayList<>()).add(d);
            }

            for (java.util.Map.Entry<Integer, List<Document>> entry : groupedDocs.entrySet()) {
                documentsContainer.add(createNomineeDocumentBundleCard(entry.getKey(), entry.getValue()));
                documentsContainer.add(Box.createVerticalStrut(15));
            }
        }
        documentsContainer.revalidate();
        documentsContainer.repaint();
    }

    private JPanel createNomineeDocumentBundleCard(int nomineeId, List<Document> dList) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E0E0E0"), 1, true),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel headerLabel = new JLabel("Nominee ID: " + nomineeId + " - Documents");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setBorder(new EmptyBorder(0, 0, 10, 0));
        card.add(headerLabel, BorderLayout.NORTH);

        JPanel docsListPanel = new JPanel();
        docsListPanel.setLayout(new BoxLayout(docsListPanel, BoxLayout.Y_AXIS));
        docsListPanel.setBackground(Color.WHITE);

        List<Document> userDocs = new java.util.ArrayList<>();
        List<Document> nomineeDocs = new java.util.ArrayList<>();
        
        for (Document d : dList) {
            if ("User Uploaded".equalsIgnoreCase(d.getVerificationStatus())) {
                userDocs.add(d);
            } else {
                nomineeDocs.add(d);
            }
        }

        if (!userDocs.isEmpty()) {
            JLabel refHeader = new JLabel("User Uploaded Reference Documents (No verification required)");
            refHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
            refHeader.setForeground(Color.decode("#4B5563"));
            docsListPanel.add(refHeader);
            docsListPanel.add(Box.createVerticalStrut(10));
            for (Document d : userDocs) {
                docsListPanel.add(createDocRow(d));
            }
            docsListPanel.add(Box.createVerticalStrut(10));
        }

        if (!nomineeDocs.isEmpty()) {
            JLabel actionHeader = new JLabel("Nominee Uploaded Documents (Requires Admin Action)");
            actionHeader.setFont(new Font("Segoe UI", Font.BOLD, 14));
            actionHeader.setForeground(Color.decode("#4B5563"));
            docsListPanel.add(actionHeader);
            docsListPanel.add(Box.createVerticalStrut(10));
            for (Document d : nomineeDocs) {
                docsListPanel.add(createDocRow(d));
            }
            docsListPanel.add(Box.createVerticalStrut(10));
        }

        card.add(docsListPanel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createDocRow(Document d) {
        JPanel docRow = new JPanel(new BorderLayout(10, 5));
        docRow.setBackground(Color.decode("#FAFAFA"));
        docRow.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.decode("#EEEEEE"), 1, true),
            new EmptyBorder(10, 10, 10, 10)
        ));

        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 2, 2));
        infoPanel.setBackground(Color.decode("#FAFAFA"));
        
        JLabel titleLabel = new JLabel("Document ID: " + d.getDocumentId() + " | Type: " + d.getDocumentType());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String fileName = "Unknown";
        if (d.getDocumentPath() != null) {
            fileName = new java.io.File(d.getDocumentPath()).getName();
        }
        JLabel detailsLabel = new JLabel("Uploaded: " + d.getUploadDate() + " | File: " + fileName);
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(Color.DARK_GRAY);

        JLabel statusLabel = new JLabel("Status: " + d.getVerificationStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        infoPanel.add(titleLabel);
        infoPanel.add(detailsLabel);
        infoPanel.add(statusLabel);
        docRow.add(infoPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.decode("#FAFAFA"));

        if (d.getDocumentPath() != null && !d.getDocumentPath().isEmpty()) {
            JButton viewBtn = new JButton("View File");
            viewBtn.setBackground(Color.decode("#1A73E8"));
            viewBtn.setForeground(Color.WHITE);
            viewBtn.setFocusPainted(false);
            viewBtn.addActionListener(e -> {
                if (Desktop.isDesktopSupported()) {
                    try {
                        java.io.File f = new java.io.File(d.getDocumentPath());
                        if (f.exists()) {
                            Desktop.getDesktop().open(f);
                        } else {
                            JOptionPane.showMessageDialog(this, "File not found.", "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                }
            });
            actionPanel.add(viewBtn);
        }

        if ("Pending".equalsIgnoreCase(d.getVerificationStatus())) {
            JButton verifyBtn = new JButton("Verify");
            verifyBtn.setBackground(Color.decode("#28A745"));
            verifyBtn.setForeground(Color.WHITE);
            verifyBtn.setFocusPainted(false);
            
            JButton rejectBtn = new JButton("Reject");
            rejectBtn.setBackground(Color.decode("#DC3545"));
            rejectBtn.setForeground(Color.WHITE);
            rejectBtn.setFocusPainted(false);

            verifyBtn.addActionListener(e -> {
                documentDAO.updateDocumentStatus(d.getDocumentId(), "Verified");
                loadDocuments();
            });
            
            rejectBtn.addActionListener(e -> {
                documentDAO.updateDocumentStatus(d.getDocumentId(), "Rejected");
                loadDocuments();
            });

            actionPanel.add(verifyBtn);
            actionPanel.add(rejectBtn);
        } else {
            if ("Verified".equalsIgnoreCase(d.getVerificationStatus())) {
                statusLabel.setForeground(Color.decode("#0F9D58"));
            } else if ("User Uploaded".equalsIgnoreCase(d.getVerificationStatus())) {
                statusLabel.setForeground(Color.decode("#1A73E8"));
            } else {
                statusLabel.setForeground(Color.decode("#DB4437"));
            }
        }

        docRow.add(actionPanel, BorderLayout.EAST);
        
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(Color.WHITE);
        wrapper.add(docRow, BorderLayout.CENTER);
        wrapper.setBorder(new EmptyBorder(0, 0, 10, 0));
        return wrapper;
    }

    private void loadUsers() {
        usersContainer.removeAll();
        List<User> list = userDAO.getAllUsers();
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No users found.");
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            usersContainer.add(Box.createVerticalStrut(20));
            usersContainer.add(empty);
        } else {
            for (User u : list) {
                JPanel card = new JPanel(new BorderLayout(10, 10));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.decode("#E0E0E0")),
                    new EmptyBorder(10, 10, 10, 10)
                ));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

                JLabel info = new JLabel("ID: " + u.getUserId() + " | Name: " + u.getName() + " | Status: " + u.getStatus());
                info.setFont(new Font("Segoe UI", Font.BOLD, 14));
                card.add(info, BorderLayout.CENTER);

                if ("ACTIVE".equalsIgnoreCase(u.getStatus())) {
                    JButton btn = new JButton("Mark Deceased");
                    btn.setBackground(Color.decode("#DC3545"));
                    btn.setForeground(Color.WHITE);
                    btn.addActionListener(e -> {
                        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure? This sets status INACTIVE and triggers asset transfer to PENDING.", "Confirm", JOptionPane.YES_NO_OPTION);
                        if(confirm == JOptionPane.YES_OPTION) {
                            userDAO.updateUserStatus(u.getUserId(), "INACTIVE");
                            loadUsers();
                            loadAuditLogs();
                        }
                    });
                    card.add(btn, BorderLayout.EAST);
                } else {
                    JLabel label = new JLabel("INACTIVE");
                    label.setForeground(Color.RED);
                    card.add(label, BorderLayout.EAST);
                }
                usersContainer.add(card);
                usersContainer.add(Box.createVerticalStrut(10));
            }
        }
        usersContainer.revalidate();
        usersContainer.repaint();
    }

    private void loadAuditLogs() {
        auditLogsContainer.removeAll();
        List<AuditLog> list = auditDAO.getAllAuditLogs();
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No audit logs found.");
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            auditLogsContainer.add(Box.createVerticalStrut(20));
            auditLogsContainer.add(empty);
        } else {
            for (AuditLog log : list) {
                JPanel card = new JPanel(new BorderLayout(5, 5));
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.decode("#E0E0E0")),
                    new EmptyBorder(10, 10, 10, 10)
                ));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

                String text = String.format("[%s] %s Action by %s (ID %d) on %s (Entity %d)", 
                    log.getTimestamp(), log.getActionType(), log.getActorRole(), log.getActorId(), log.getEntityName(), log.getEntityId());
                JLabel info = new JLabel(text);
                info.setFont(new Font("Consolas", Font.PLAIN, 12));
                card.add(info, BorderLayout.CENTER);
                auditLogsContainer.add(card);
                auditLogsContainer.add(Box.createVerticalStrut(5));
            }
        }
        auditLogsContainer.revalidate();
        auditLogsContainer.repaint();
    }

    private void showChangePasswordDialog() {
        JDialog dialog = new JDialog(this, "Change Password", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPasswordField currPassField = new JPasswordField();
        JPasswordField newPassField = new JPasswordField();
        JPasswordField confPassField = new JPasswordField();

        panel.add(new JLabel("Current Password:"));
        panel.add(currPassField);
        panel.add(new JLabel("New Password:"));
        panel.add(newPassField);
        panel.add(new JLabel("Confirm Password:"));
        panel.add(confPassField);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(Color.decode("#28A745"));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.addActionListener(e -> {
            String currPass = new String(currPassField.getPassword());
            String newPass = new String(newPassField.getPassword());
            String confPass = new String(confPassField.getPassword());

            Admin ca = adminDAO.getAdminById(adminId);
            if (ca == null) return;
            AuthDAO.AuthResult ar = authDAO.authenticate(ca.getUsername(), currPass);
            if (ar == null || !"Admin".equals(ar.role) || ar.id != adminId) {
                JOptionPane.showMessageDialog(dialog, "Incorrect current password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.isEmpty() || !newPass.equals(confPass)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match or are empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authDAO.changePassword(adminId, "Admin", newPass)) {
                JOptionPane.showMessageDialog(dialog, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog, "Failed to change password.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(new JLabel(""));
        panel.add(saveBtn);

        dialog.add(panel);
        dialog.setVisible(true);
    }

    private void showDeleteAccountDialog() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to permanently delete your administrator account?",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = adminDAO.deleteAdmin(adminId);
            if (success) {
                authDAO.deleteLogin(adminId, "Admin");
                JOptionPane.showMessageDialog(this, "Administrator account deleted successfully.", "Account Deleted", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new LoginUI();
            } else {
                JOptionPane.showMessageDialog(this, "Action Blocked: Cannot delete the last active administrator.", "Access Denied", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createInfoField(String labelText, String valueText) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(Color.decode("#888888"));
        
        JLabel val = new JLabel(valueText != null && !valueText.isEmpty() ? valueText : "N/A");
        val.setFont(new Font("Segoe UI", Font.BOLD, 15));
        val.setForeground(Color.DARK_GRAY);
        if ("Account Status".equals(labelText) && "ACTIVE".equalsIgnoreCase(valueText)) {
            val.setForeground(Color.decode("#0F9D58"));
        } else if ("Account Status".equals(labelText) && "INACTIVE".equalsIgnoreCase(valueText)) {
             val.setForeground(Color.RED);
        }
        
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(5));
        panel.add(val);
        return panel;
    }

    public JPanel createModernSection(String title, JPanel content) {
        JPanel section = new JPanel(new BorderLayout(0, 15));
        section.setBackground(Color.WHITE);
        section.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E5E7EB"), 1, true),
                new EmptyBorder(25, 30, 25, 30)
        ));
        section.setMaximumSize(new Dimension(800, Integer.MAX_VALUE));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);

        if (title != null) {
            JLabel header = new JLabel(title);
            header.setFont(new Font("Segoe UI", Font.BOLD, 18));
            header.setForeground(Color.decode("#111827"));
            section.add(header, BorderLayout.NORTH);
        }
        section.add(content, BorderLayout.CENTER);
        return section;
    }
}