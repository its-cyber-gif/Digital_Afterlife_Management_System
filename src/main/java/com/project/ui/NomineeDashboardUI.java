package com.project.ui;

import com.project.dao.AccessRequestDAO;
import com.project.dao.AssetDAO;
import com.project.dao.DocumentDAO;
import com.project.model.AccessRequest;
import com.project.dao.NomineeDAO;
import com.project.model.Nominee;
import com.project.model.DigitalAsset;
import com.project.model.Document;
import com.project.dao.NotificationDAO;
import com.project.model.Notification;
import com.project.dao.UserDAO;
import com.project.model.User;
import com.project.dao.AuthDAO;
import com.project.dao.AssetNomineeDAO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class NomineeDashboardUI extends JFrame {

    private int nomineeId;
    private AccessRequestDAO dao = new AccessRequestDAO();
    private AssetDAO assetDAO = new AssetDAO();
    private DocumentDAO documentDAO = new DocumentDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();
    private NomineeDAO nomineeDAO = new NomineeDAO();
    private UserDAO userDAO = new UserDAO();
    private AuthDAO authDAO = new AuthDAO();
    private AssetNomineeDAO assetNomineeDAO = new AssetNomineeDAO();

    static class ComboItem {
        private int id;
        private String label;
        public ComboItem(int id, String label) {
            this.id = id;
            this.label = label;
        }
        public int getId() { return this.id; }
        @Override
        public String toString() { return label; }
    }

    private JPanel contentPanel;
    private CardLayout cardLayout;

    private JPanel requestsContainer;
    private JPanel notificationsContainer;

    private JButton activeButton;
    private java.util.List<JButton> navButtons = new java.util.ArrayList<>();

    public NomineeDashboardUI(int nomineeId) {
        this.nomineeId = nomineeId;

        setTitle("Nominee Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);
        
        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color sidebarBg = Color.decode("#1E232B");
        Color contentBg = Color.decode("#F4F6F9");
        Color sidebarText = Color.decode("#A0A5AA");

        JPanel main = new JPanel(new BorderLayout());

        Nominee currentNominee = nomineeDAO.getNomineeById(nomineeId);
        String dynamicName = currentNominee != null ? currentNominee.getName() : "Nominee " + nomineeId;
        String dynamicUsername = currentNominee != null && currentNominee.getUsername() != null ? currentNominee.getUsername() : "nominee" + nomineeId + "@system.com";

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

        JLabel nameLabel = new JLabel(dynamicName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel emailLabel = new JLabel(dynamicUsername);
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        emailLabel.setForeground(sidebarText);
        emailLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel iconLabel = new JLabel(createProfileIcon());
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        profileArea.add(iconLabel);
        profileArea.add(Box.createVerticalStrut(15));
        profileArea.add(nameLabel);
        profileArea.add(Box.createVerticalStrut(5));
        profileArea.add(emailLabel);

        sidebar.add(profileArea);

        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(contentBg);

        // Sidebar Navigation
        JButton btnAccount = createNavButton("My Account", "account");
        JButton btnRequests = createNavButton("My Requests", "requests");
        JButton btnNotifs = createNavButton("Notifications", "notifications");
        
        sidebar.add(btnAccount);
        sidebar.add(btnRequests);
        sidebar.add(btnNotifs);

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

        if (currentNominee != null) {
            // Profile Header Card
            JPanel headerContent = new JPanel();
            headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.X_AXIS));
            headerContent.setBackground(Color.WHITE);
            
            JLabel iconLbl = new JLabel(createProfileIcon());
            
            JPanel namePanel = new JPanel();
            namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
            namePanel.setBackground(Color.WHITE);
            namePanel.setBorder(new EmptyBorder(0, 20, 0, 0));
            
            JLabel topName = new JLabel(currentNominee.getName());
            topName.setFont(new Font("Segoe UI", Font.BOLD, 22));
            topName.setForeground(Color.decode("#111827"));
            
            JLabel topRole = new JLabel("Nominee Account");
            topRole.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            topRole.setForeground(Color.decode("#6B7280"));

            namePanel.add(topName);
            namePanel.add(Box.createVerticalStrut(5));
            namePanel.add(topRole);
            
            headerContent.add(iconLbl);
            headerContent.add(namePanel);
            headerContent.add(Box.createHorizontalGlue());
            
            JPanel profileHeaderCard = createModernSection(null, headerContent);

            String associatedUserName = "Unknown";
            User associatedUser = userDAO.getUserById(currentNominee.getUserId());
            if (associatedUser != null) {
                associatedUserName = associatedUser.getName();
            }
            
            // Personal Information Card
            JPanel infoGrid = new JPanel(new GridLayout(0, 2, 40, 30));
            infoGrid.setBackground(Color.WHITE);
            infoGrid.setBorder(new EmptyBorder(10, 0, 0, 0));

            infoGrid.add(createInfoField("First Name", currentNominee.getName()));
            infoGrid.add(createInfoField("Username", currentNominee.getUsername() != null ? currentNominee.getUsername() : "N/A"));
            infoGrid.add(createInfoField("Assigned By", associatedUserName));
            infoGrid.add(createInfoField("Relationship", currentNominee.getRelationship()));
            infoGrid.add(createInfoField("Email Address", currentNominee.getEmail()));
            infoGrid.add(createInfoField("Phone Number", currentNominee.getPhone()));
            infoGrid.add(createInfoField("Date of Birth", currentNominee.getDateOfBirth() != null ? currentNominee.getDateOfBirth().toString() : "N/A"));
            infoGrid.add(createInfoField("Government ID", currentNominee.getGovtId()));
            infoGrid.add(createInfoField("Gender", currentNominee.getGender()));
            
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
        }

        JScrollPane accountScroll = new JScrollPane(accountContainer);
        accountScroll.setBorder(BorderFactory.createEmptyBorder());
        accountScroll.getVerticalScrollBar().setUnitIncrement(16);
        accountScroll.setOpaque(false);
        accountScroll.getViewport().setOpaque(false);
        
        accountCard.add(accountScroll, BorderLayout.CENTER);
        contentPanel.add(accountCard, "account");

        // 1. Requests Card
        JPanel requestsCard = createCardPanel("My Requests", contentBg);
        
        // Build the unified form from previous adjustments
        JComboBox<ComboItem> assetCombo = new JComboBox<>();
        assetCombo.setFont(mainFont);
        List<Integer> assignedAssetIds = assetNomineeDAO.getAssetIdsByNominee(nomineeId);
        for (Integer aid : assignedAssetIds) {
            DigitalAsset da = assetDAO.getAssetById(aid);
            if (da != null) {
                assetCombo.addItem(new ComboItem(aid, da.getAssetType() + " (" + da.getProviderName() + ")"));
            }
        }
        
        String[] docTypes = {"Identity Proof", "Relationship Proof", "Other"};
        JComboBox<String> docTypeCombo = new JComboBox<>(docTypes);
        docTypeCombo.setFont(mainFont);
        
        JTextField docPathField = new JTextField(15);
        docPathField.setFont(mainFont);
        docPathField.setEditable(false);
        
        JButton browseDocBtn = new JButton("Browse Identity Proof");
        browseDocBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        browseDocBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                docPathField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JButton submitBtn = new JButton("Submit Request");
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setBackground(Color.decode("#1A73E8"));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFocusPainted(false);

        JTextField deathCertField = new JTextField(15);
        deathCertField.setFont(mainFont);
        deathCertField.setEditable(false);
        JButton browseDeathCertBtn = new JButton("Browse Death Cert");
        browseDeathCertBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        browseDeathCertBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                deathCertField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });

        JTextField deathDateField = new JTextField("YYYY-MM-DD", 10);
        deathDateField.setFont(mainFont);

        submitBtn.addActionListener(e -> {
            ComboItem selectedAsset = (ComboItem) assetCombo.getSelectedItem();
            if (selectedAsset == null) {
                JOptionPane.showMessageDialog(this, "No assets assigned to you are available for request.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int assetId = selectedAsset.getId();
            
            String path = docPathField.getText();
            String deathCertPath = deathCertField.getText();
            String deathDateStr = deathDateField.getText().trim();

            if (path == null || path.trim().isEmpty() || deathCertPath == null || deathCertPath.trim().isEmpty() || deathDateStr.isEmpty() || deathDateStr.equals("YYYY-MM-DD")) {
                JOptionPane.showMessageDialog(this, "Please provide the Date of Death and both verification documents.", "Incomplete Information", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Date deathDate;
            try {
                deathDate = Date.valueOf(deathDateStr);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid Date of Death (YYYY-MM-DD).", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            List<AccessRequest> existingRequests = dao.getRequestsByNominee(nomineeId);
            for (AccessRequest req : existingRequests) {
                if (req.getAssetId() == assetId) {
                    if ("Approved".equalsIgnoreCase(req.getRequestStatus())) {
                        JOptionPane.showMessageDialog(this, "Action Blocked: You have already been approved for this asset.", "Duplicate Request", JOptionPane.WARNING_MESSAGE);
                        return;
                    } else if ("Pending".equalsIgnoreCase(req.getRequestStatus())) {
                        JOptionPane.showMessageDialog(this, "Action Blocked: You already have a pending request for this asset.", "Duplicate Request", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
            }

            Nominee me = nomineeDAO.getNomineeById(nomineeId);
            if (me != null) {
                userDAO.updateUserDateOfDeath(me.getUserId(), deathDate);
            }

            String selectedType = (String) docTypeCombo.getSelectedItem();
            Document doc1 = new Document(nomineeId, selectedType, "Pending", new Date(System.currentTimeMillis()), path);
            documentDAO.addDocument(doc1);

            Document doc2 = new Document(nomineeId, "Death Certificate", "Pending", new Date(System.currentTimeMillis()), deathCertPath);
            documentDAO.addDocument(doc2);

            dao.addRequest(new AccessRequest(
                    assetId,
                    nomineeId,
                    new Date(System.currentTimeMillis()),
                    "Pending"
            ));

            loadRequests();
            if (assetCombo.getItemCount() > 0) {
                assetCombo.setSelectedIndex(0);
            }
            docPathField.setText("");
            deathCertField.setText("");
            deathDateField.setText("YYYY-MM-DD");
            JOptionPane.showMessageDialog(this, "Documents Uploaded & Asset Requested Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        });

        JPanel actionPanel = new JPanel(new GridLayout(4, 1, 0, 5));
        actionPanel.setBackground(contentBg);
        actionPanel.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.decode("#BEBEBE")), "Request Asset & Upload Verification Documents", 0, 0, new Font("Segoe UI", Font.BOLD, 14)));

        JPanel docPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        docPanel.setBackground(contentBg);
        docPanel.add(new JLabel("Type:"));
        docPanel.add(docTypeCombo);
        docPanel.add(new JLabel("File:"));
        docPanel.add(docPathField);
        docPanel.add(browseDocBtn);

        JPanel deathPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        deathPanel.setBackground(contentBg);
        deathPanel.add(new JLabel("Date of Death:"));
        deathPanel.add(deathDateField);
        deathPanel.add(new JLabel("Death Cert File:"));
        deathPanel.add(deathCertField);
        deathPanel.add(browseDeathCertBtn);

        JPanel assetPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        assetPanel.setBackground(contentBg);
        JLabel assetLabel = new JLabel("Available Asset:");
        assetLabel.setFont(mainFont);
        assetPanel.add(assetLabel);
        assetPanel.add(assetCombo);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        btnPanel.setBackground(contentBg);
        btnPanel.add(submitBtn);

        actionPanel.add(assetPanel);
        actionPanel.add(docPanel);
        actionPanel.add(deathPanel);
        actionPanel.add(btnPanel);
        
        requestsContainer = new JPanel();
        requestsContainer.setLayout(new BoxLayout(requestsContainer, BoxLayout.Y_AXIS));
        requestsContainer.setBackground(contentBg);
        JScrollPane requestsScroll = new JScrollPane(requestsContainer);
        requestsScroll.setBorder(BorderFactory.createEmptyBorder());
        requestsScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        requestsCard.add(actionPanel, BorderLayout.NORTH);
        requestsCard.add(requestsScroll, BorderLayout.CENTER);
        contentPanel.add(requestsCard, "requests");

        // 2. Notifications Card
        JPanel notificationsCard = createCardPanel("Notifications", contentBg);
        notificationsContainer = new JPanel();
        notificationsContainer.setLayout(new BoxLayout(notificationsContainer, BoxLayout.Y_AXIS));
        notificationsContainer.setBackground(contentBg);
        JScrollPane notifScroll = new JScrollPane(notificationsContainer);
        notifScroll.setBorder(BorderFactory.createEmptyBorder());
        notifScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        notificationsCard.add(notifScroll, BorderLayout.CENTER);
        contentPanel.add(notificationsCard, "notifications");

        main.add(sidebar, BorderLayout.WEST);
        main.add(contentPanel, BorderLayout.CENTER);

        add(main);
        
        loadRequests();
        loadNotifications();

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
        List<AccessRequest> list = dao.getRequestsByNominee(nomineeId);

        if (list.isEmpty()) {
            JLabel emptyLabel = new JLabel("No requests found.");
            emptyLabel.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            requestsContainer.add(Box.createVerticalStrut(20));
            requestsContainer.add(emptyLabel);
        } else {
            for (AccessRequest r : list) {
                JPanel card = createRequestCard(r);
                requestsContainer.add(card);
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
        
        DigitalAsset asset = assetDAO.getAssetById(r.getAssetId());
        String cardTitle = "Asset: Unknown";
        String assetDetails = "Details unavailable";
        if (asset != null) {
            cardTitle = "Asset: " + asset.getAssetType();
            assetDetails = "Provider: " + asset.getProviderName();
        }
        
        JLabel reqIdLabel = new JLabel(cardTitle);
        reqIdLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel assetLabel = new JLabel(assetDetails);
        assetLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        assetLabel.setForeground(Color.DARK_GRAY);

        JLabel statusLabel = new JLabel("Status: " + r.getRequestStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        if ("Approved".equalsIgnoreCase(r.getRequestStatus())) {
            statusLabel.setForeground(Color.decode("#0F9D58"));
        } else if ("Rejected".equalsIgnoreCase(r.getRequestStatus())) {
            statusLabel.setForeground(Color.decode("#DB4437"));
        } else {
            statusLabel.setForeground(Color.decode("#F4B400"));
        }

        infoPanel.add(reqIdLabel);
        infoPanel.add(assetLabel);
        infoPanel.add(statusLabel);

        card.add(infoPanel, BorderLayout.CENTER);

        if ("Approved".equalsIgnoreCase(r.getRequestStatus()) && asset != null) {
            JButton viewFileBtn = new JButton("View File");
            viewFileBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            viewFileBtn.setBackground(Color.decode("#1A73E8"));
            viewFileBtn.setForeground(Color.WHITE);
            viewFileBtn.setFocusPainted(false);
            
            viewFileBtn.addActionListener(e -> {
                if (asset.getFile() == null) {
                    JOptionPane.showMessageDialog(this, "No file is attached to this asset.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                if (Desktop.isDesktopSupported()) {
                    try {
                        java.io.File f = new java.io.File(asset.getFile());
                        if (f.exists()) {
                            Desktop.getDesktop().open(f);
                        } else {
                            JOptionPane.showMessageDialog(this, "File not found on disk: " + f.getAbsolutePath(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error opening file.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Desktop not supported.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            });
            
            JButton downloadBtn = new JButton("Download");
            downloadBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            downloadBtn.setBackground(Color.decode("#34A853"));
            downloadBtn.setForeground(Color.WHITE);
            downloadBtn.setFocusPainted(false);
            
            downloadBtn.addActionListener(e -> {
                if (asset.getFile() == null) {
                    JOptionPane.showMessageDialog(this, "No file is attached to this asset.", "Info", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                java.io.File sourceFile = new java.io.File(asset.getFile());
                if (!sourceFile.exists()) {
                    JOptionPane.showMessageDialog(this, "Source file not found.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                JFileChooser fileChooser = new JFileChooser();
                fileChooser.setDialogTitle("Save File");
                fileChooser.setSelectedFile(new java.io.File(sourceFile.getName()));
                if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                    java.io.File fileToSave = fileChooser.getSelectedFile();
                    try {
                        java.nio.file.Files.copy(sourceFile.toPath(), fileToSave.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                        JOptionPane.showMessageDialog(this, "File Downloaded to:\n" + fileToSave.getAbsolutePath(), "Success", JOptionPane.INFORMATION_MESSAGE);
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(this, "Error saving file.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });

            JPanel subActionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            subActionPanel.setBackground(Color.WHITE);
            subActionPanel.add(downloadBtn);
            subActionPanel.add(viewFileBtn);
            card.add(subActionPanel, BorderLayout.EAST);
        }

        return card;
    }

    private void loadNotifications() {
        notificationsContainer.removeAll();
        List<Notification> list = notificationDAO.getNotificationsByRecipient(nomineeId);
        if (list.isEmpty()) {
            JLabel empty = new JLabel("No new notifications.");
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            notificationsContainer.add(Box.createVerticalStrut(20));
            notificationsContainer.add(empty);
        } else {
            for (Notification n : list) {
                JPanel card = new JPanel(new BorderLayout());
                card.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Color.decode("#E0E0E0")),
                    new EmptyBorder(10, 10, 10, 10)
                ));
                card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
                
                String text = String.format("[%s] %s (%s)", n.getCreatedAt(), n.getMessage(), n.getReadStatus());
                JLabel info = new JLabel(text);
                info.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                card.add(info, BorderLayout.CENTER);
                
                notificationsContainer.add(card);
                notificationsContainer.add(Box.createVerticalStrut(5));
            }
        }
        notificationsContainer.revalidate();
        notificationsContainer.repaint();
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

            Nominee cn = nomineeDAO.getNomineeById(nomineeId);
            if (cn == null) return;
            AuthDAO.AuthResult ar = authDAO.authenticate(cn.getUsername(), currPass);
            if (ar == null || !"Nominee".equals(ar.role) || ar.id != nomineeId) {
                JOptionPane.showMessageDialog(dialog, "Incorrect current password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.isEmpty() || !newPass.equals(confPass)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match or are empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authDAO.changePassword(nomineeId, "Nominee", newPass)) {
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
                "Are you sure you want to permanently delete your account?\nAll associated data will be removed.",
                "Delete Account", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            nomineeDAO.deleteNominee(nomineeId);
            authDAO.deleteLogin(nomineeId, "Nominee");
            JOptionPane.showMessageDialog(this, "Account deleted successfully.", "Account Deleted", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginUI();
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