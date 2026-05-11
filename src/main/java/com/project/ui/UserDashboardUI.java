package com.project.ui;

import com.project.dao.AssetDAO;
import com.project.dao.AssetNomineeDAO;
import com.project.dao.DocumentDAO;
import com.project.dao.NomineeDAO;
import com.project.model.DigitalAsset;
import com.project.model.Document;
import com.project.model.Nominee;
import com.project.model.User;
import com.project.dao.UserDAO;
import com.project.dao.AuthDAO;
import com.project.dao.NotificationDAO;
import com.project.model.Notification;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class UserDashboardUI extends JFrame {

    private int userId;
    private AssetDAO assetDAO = new AssetDAO();
    private NomineeDAO nomineeDAO = new NomineeDAO();
    private AssetNomineeDAO assetNomineeDAO = new AssetNomineeDAO();
    private DocumentDAO documentDAO = new DocumentDAO();
    private UserDAO userDAO = new UserDAO();
    private AuthDAO authDAO = new AuthDAO();
    private NotificationDAO notificationDAO = new NotificationDAO();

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

    private JPanel assetsContainer;
    private JPanel nomineesContainer;
    private JPanel notificationsContainer;

    private JButton activeButton;
    private java.util.List<JButton> navButtons = new java.util.ArrayList<>();

    public UserDashboardUI(int userId) {
        this.userId = userId;

        setTitle("User Dashboard");
        setSize(1100, 750);
        setLocationRelativeTo(null);

        Font mainFont = new Font("Segoe UI", Font.PLAIN, 14);
        Color sidebarBg = Color.decode("#1E232B");
        Color contentBg = Color.decode("#F4F6F9");
        Color sidebarText = Color.decode("#A0A5AA");

        JPanel main = new JPanel(new BorderLayout());

        User currentUser = userDAO.getUserById(userId);
        String userName = currentUser != null ? currentUser.getName() : "User";
        String userUsername = currentUser != null ? currentUser.getUsername() : "user";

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

        JLabel nameLabel = new JLabel(userName);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel usernameLabel = new JLabel(userUsername);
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
        JButton btnAssets = createNavButton("My Assets", "assets");
        JButton btnNominees = createNavButton("My Nominees", "nominees");
        JButton btnNotifications = createNavButton("Notifications", "notifications");
        
        sidebar.add(btnAccount);
        sidebar.add(btnAssets);
        sidebar.add(btnNominees);
        sidebar.add(btnNotifications);

        setActiveButton(btnAccount); // Default active tab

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

        if (currentUser != null) {
            // Profile Header Card
            JPanel headerContent = new JPanel();
            headerContent.setLayout(new BoxLayout(headerContent, BoxLayout.X_AXIS));
            headerContent.setBackground(Color.WHITE);
            
            JLabel iconLbl = new JLabel(createProfileIcon());
            
            JPanel namePanel = new JPanel();
            namePanel.setLayout(new BoxLayout(namePanel, BoxLayout.Y_AXIS));
            namePanel.setBackground(Color.WHITE);
            namePanel.setBorder(new EmptyBorder(0, 20, 0, 0));
            
            JLabel topName = new JLabel(currentUser.getName());
            topName.setFont(new Font("Segoe UI", Font.BOLD, 22));
            topName.setForeground(Color.decode("#111827"));
            
            JLabel topRole = new JLabel("User Account");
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

            infoGrid.add(createInfoField("First Name", currentUser.getName()));
            infoGrid.add(createInfoField("Username", currentUser.getUsername()));
            infoGrid.add(createInfoField("Email address", currentUser.getEmail()));
            infoGrid.add(createInfoField("Phone", currentUser.getPhone()));
            infoGrid.add(createInfoField("Date of Birth", currentUser.getDateOfBirth() != null ? currentUser.getDateOfBirth().toString() : ""));
            infoGrid.add(createInfoField("Govt ID", currentUser.getPanAadhaarPassportNo()));
            infoGrid.add(createInfoField("Account Status", currentUser.getStatus()));
            infoGrid.add(createInfoField("Gender", currentUser.getGender()));
            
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

        // 1. Assets Card
        JPanel assetsCard = createCardPanel("My Assets", contentBg);
        assetsContainer = new JPanel();
        assetsContainer.setLayout(new BoxLayout(assetsContainer, BoxLayout.Y_AXIS));
        assetsContainer.setBackground(contentBg);
        JScrollPane assetsScroll = new JScrollPane(assetsContainer);
        assetsScroll.setBorder(BorderFactory.createEmptyBorder());
        assetsScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        assetsCard.add(createAssetForm(mainFont, contentBg), BorderLayout.NORTH);
        assetsCard.add(assetsScroll, BorderLayout.CENTER);
        contentPanel.add(assetsCard, "assets");

        // 2. Nominees Card
        JPanel nomineesCard = createCardPanel("My Nominees", contentBg);
        nomineesContainer = new JPanel();
        nomineesContainer.setLayout(new BoxLayout(nomineesContainer, BoxLayout.Y_AXIS));
        nomineesContainer.setBackground(contentBg);
        JScrollPane nomineesScroll = new JScrollPane(nomineesContainer);
        nomineesScroll.setBorder(BorderFactory.createEmptyBorder());
        nomineesScroll.getVerticalScrollBar().setUnitIncrement(16);

        nomineesCard.add(createNomineeForm(mainFont, contentBg), BorderLayout.NORTH);
        nomineesCard.add(nomineesScroll, BorderLayout.CENTER);
        contentPanel.add(nomineesCard, "nominees");

        // 3. Notifications Card
        JPanel notificationsCard = createCardPanel("Notifications", contentBg);
        notificationsContainer = new JPanel();
        notificationsContainer.setLayout(new BoxLayout(notificationsContainer, BoxLayout.Y_AXIS));
        notificationsContainer.setBackground(contentBg);
        JScrollPane notifScroll = new JScrollPane(notificationsContainer);
        notifScroll.setBorder(BorderFactory.createEmptyBorder());
        notifScroll.getVerticalScrollBar().setUnitIncrement(16);
        
        notificationsCard.add(notifScroll, BorderLayout.CENTER);
        contentPanel.add(notificationsCard, "notifications");

        // Assemble Layout
        main.add(sidebar, BorderLayout.WEST);
        main.add(contentPanel, BorderLayout.CENTER);

        add(main);
        
        loadAssets();
        loadNominees();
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

    private JPanel createAssetForm(Font mainFont, Color bgColor) {
        JPanel form = new JPanel(new GridLayout(2, 6, 10, 10));
        form.setBackground(bgColor);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.decode("#BEBEBE")),
                "Add New Asset", 0, 0, new Font("Segoe UI", Font.BOLD, 14)));

        JTextField type = new JTextField();
        JTextField provider = new JTextField();
        
        String[] delays = {"Immediate (0 days)", "30 Days", "60 Days", "90 Days", "180 Days", "1 Year (365 days)", "2 Years (730 days)"};
        JComboBox<String> unlockDelayCombo = new JComboBox<>(delays);

        type.setFont(mainFont);
        provider.setFont(mainFont);
        unlockDelayCombo.setFont(mainFont);

        JPanel filePanel = new JPanel(new BorderLayout(5, 0));
        filePanel.setBackground(bgColor);
        JTextField file = new JTextField();
        file.setFont(mainFont);
        JButton browseBtn = new JButton("Browse");
        browseBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                file.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        filePanel.add(file, BorderLayout.CENTER);
        filePanel.add(browseBtn, BorderLayout.EAST);

        JButton addBtn = new JButton("Add Asset");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setBackground(Color.decode("#1A73E8"));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        addBtn.addActionListener(e -> {
            Integer delayDays = 0;
            switch(unlockDelayCombo.getSelectedIndex()) {
                case 0: delayDays = null; break; // Immediate
                case 1: delayDays = 30; break;
                case 2: delayDays = 60; break;
                case 3: delayDays = 90; break;
                case 4: delayDays = 180; break;
                case 5: delayDays = 365; break;
                case 6: delayDays = 730; break;
            }

            DigitalAsset asset = new DigitalAsset(userId, type.getText(), provider.getText(), "Active", file.getText(),
                    delayDays);
            assetDAO.addAsset(asset);
            loadAssets();

            type.setText("");
            provider.setText("");
            file.setText("");
            unlockDelayCombo.setSelectedIndex(0);
        });

        form.add(new JLabel("Type"));
        form.add(new JLabel("Provider"));
        form.add(new JLabel("File"));
        form.add(new JLabel("Unlock Delay"));
        form.add(new JLabel("")); 

        form.add(type);
        form.add(provider);
        form.add(filePanel);
        form.add(unlockDelayCombo);
        form.add(addBtn);

        return form;
    }

    private JPanel createNomineeForm(Font mainFont, Color bgColor) {
        JPanel form = new JPanel(new GridLayout(4, 6, 10, 10));
        form.setBackground(bgColor);
        form.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(Color.decode("#BEBEBE")),
                "Add New Nominee", 0, 0, new Font("Segoe UI", Font.BOLD, 14)));

        JTextField nameField = new JTextField(10);
        JTextField relField = new JTextField(10);
        JTextField emailField = new JTextField(10);
        JTextField phoneField = new JTextField(10);
        JTextField dobField = new JTextField(10);
        JTextField govtIdField = new JTextField(10);
        JTextField userField = new JTextField(10);
        JPasswordField passField = new JPasswordField(10);
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Other", "Prefer not to say"});

        nameField.setFont(mainFont);
        relField.setFont(mainFont);
        emailField.setFont(mainFont);
        phoneField.setFont(mainFont);
        dobField.setFont(mainFont);
        govtIdField.setFont(mainFont);
        userField.setFont(mainFont);
        passField.setFont(mainFont);
        genderCombo.setFont(mainFont);

        JPanel filePanel = new JPanel(new BorderLayout(5, 0));
        filePanel.setBackground(bgColor);
        JTextField fileField = new JTextField();
        fileField.setFont(mainFont);
        fileField.setEditable(false);
        JButton browseBtn = new JButton("Browse");
        browseBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        browseBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                fileField.setText(chooser.getSelectedFile().getAbsolutePath());
            }
        });
        filePanel.add(fileField, BorderLayout.CENTER);
        filePanel.add(browseBtn, BorderLayout.EAST);

        JButton addBtn = new JButton("Add Nominee");
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addBtn.setBackground(Color.decode("#1A73E8"));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);

        addBtn.addActionListener(e -> {
            String uname = userField.getText();
            String pwd = new String(passField.getPassword());
            if (nameField.getText().isEmpty() || relField.getText().isEmpty() || uname.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Required fields are missing.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            java.sql.Date dob = null;
            try {
                if (!dobField.getText().isEmpty() && !dobField.getText().trim().equals("YYYY-MM-DD")) {
                    dob = java.sql.Date.valueOf(dobField.getText().trim());
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid DOB format. Use YYYY-MM-DD", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            String gender = (String) genderCombo.getSelectedItem();
            int newNomineeId = nomineeDAO.addNominee(new Nominee(userId, nameField.getText(), relField.getText(), uname, pwd, emailField.getText(), phoneField.getText(), dob, govtIdField.getText(), gender));
            if (newNomineeId == -1) {
                JOptionPane.showMessageDialog(this, "Failed to add nominee. Username might already exist.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String uploadedDoc = fileField.getText();
            if (uploadedDoc != null && !uploadedDoc.trim().isEmpty()) {
                Document doc = new Document(newNomineeId, "Identity Proof (Reference)", "User Uploaded", new Date(System.currentTimeMillis()), uploadedDoc);
                documentDAO.addDocument(doc);
            }

            loadNominees();
            loadAssets(); 
            nameField.setText("");
            relField.setText("");
            emailField.setText("");
            phoneField.setText("");
            dobField.setText("");
            govtIdField.setText("");
            userField.setText("");
            passField.setText("");
            fileField.setText("");
        });

        form.add(new JLabel("Name"));
        form.add(new JLabel("Relationship"));
        form.add(new JLabel("Email"));
        form.add(new JLabel("Phone"));
        form.add(new JLabel("DOB (YYYY-MM-DD)"));
        form.add(new JLabel("Verification Doc"));

        form.add(nameField);
        form.add(relField);
        form.add(emailField);
        form.add(phoneField);
        form.add(dobField);
        form.add(filePanel);

        form.add(new JLabel("Govt ID"));
        form.add(new JLabel("Username"));
        form.add(new JLabel("Password"));
        form.add(new JLabel("Gender")); 
        form.add(new JLabel("")); 
        form.add(new JLabel("")); 
        
        form.add(govtIdField);
        form.add(userField);
        form.add(passField);
        form.add(genderCombo);
        form.add(new JLabel("")); 
        form.add(addBtn);

        return form;
    }

    private void loadAssets() {
        assetsContainer.removeAll();
        List<DigitalAsset> list = assetDAO.getAssetsByUser(userId);
        List<Nominee> userNominees = nomineeDAO.getNomineesByUser(userId);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No assets found.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            assetsContainer.add(empty);
        } else {
            for (DigitalAsset a : list) {
                assetsContainer.add(createAssetCard(a, userNominees));
                assetsContainer.add(Box.createVerticalStrut(10));
            }
        }
        assetsContainer.revalidate();
        assetsContainer.repaint();
    }

    private JPanel createAssetCard(DigitalAsset a, List<Nominee> nominees) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E0E0E0"), 1, true),
                new EmptyBorder(15, 15, 15, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));

        JPanel infoPanel = new JPanel(new GridLayout(0, 1, 5, 5));
        infoPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Asset: " + a.getAssetType());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String delayText = "Immediate";
        if (a.getUnlockDelayDays() != null && a.getUnlockDelayDays() > 0) {
            delayText = a.getUnlockDelayDays() + " Days Postmortem";
        }
        JLabel detailsLabel = new JLabel("Provider: " + a.getProviderName() + " | Delay: " + delayText);
        detailsLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailsLabel.setForeground(Color.DARK_GRAY);

        JLabel statusLabel = new JLabel("Status: " + a.getStatus());
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        if ("Active".equalsIgnoreCase(a.getStatus())) {
            statusLabel.setForeground(Color.decode("#0F9D58"));
        }

        List<Integer> assignedIds = assetNomineeDAO.getNomineeIdsByAsset(a.getAssetId());
        String assignedText = "Assigned To: None";
        if (!assignedIds.isEmpty()) {
            StringBuilder sb = new StringBuilder("Assigned To: ");
            for (int i=0; i<assignedIds.size(); i++) {
                int anId = assignedIds.get(i);
                String name = "Unknown";
                for (Nominee n : nominees) {
                    if (n.getNomineeId() == anId) {
                        name = n.getName();
                        break;
                    }
                }
                sb.append(name);
                if (i < assignedIds.size() - 1) sb.append(", ");
            }
            assignedText = sb.toString();
        }
        JLabel assignedLabel = new JLabel(assignedText);
        assignedLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        assignedLabel.setForeground(Color.decode("#1A73E8"));

        infoPanel.add(titleLabel);
        infoPanel.add(detailsLabel);
        infoPanel.add(statusLabel);
        infoPanel.add(assignedLabel);
        card.add(infoPanel, BorderLayout.CENTER);

        JPanel assignPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        assignPanel.setBackground(Color.WHITE);

        assignPanel.add(new JLabel("Assign Nominee:"));

        JComboBox<ComboItem> nomineeCombo = new JComboBox<>();
        for (Nominee n : nominees) {
            nomineeCombo.addItem(new ComboItem(n.getNomineeId(), n.getName() + " (" + n.getRelationship() + ")"));
        }

        JButton assignBtn = new JButton("Assign");
        assignBtn.setBackground(Color.decode("#34A853"));
        assignBtn.setForeground(Color.WHITE);
        assignBtn.setFocusPainted(false);

        assignBtn.addActionListener(e -> {
            if (nomineeCombo.getSelectedItem() != null) {
                ComboItem selected = (ComboItem) nomineeCombo.getSelectedItem();
                int nId = selected.getId();
                boolean success = assetNomineeDAO.assignNomineeToAsset(a.getAssetId(), nId);
                if (success) {
                    JOptionPane.showMessageDialog(this, "Nominee correctly assigned to this asset!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    loadAssets();
                } else {
                    JOptionPane.showMessageDialog(this, "Nominee is already assigned to this asset.", "Info",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        });

        assignPanel.add(nomineeCombo);
        assignPanel.add(assignBtn);

        card.add(assignPanel, BorderLayout.EAST);
        return card;
    }

    private void loadNominees() {
        nomineesContainer.removeAll();
        List<Nominee> list = nomineeDAO.getNomineesByUser(userId);

        if (list.isEmpty()) {
            JLabel empty = new JLabel("No nominees added yet.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            nomineesContainer.add(empty);
        } else {
            for (Nominee n : list) {
                JPanel card = createNomineeCard(n);
                nomineesContainer.add(card);
                nomineesContainer.add(Box.createVerticalStrut(10));
            }
        }
        nomineesContainer.revalidate();
        nomineesContainer.repaint();
    }

    private JPanel createNomineeCard(Nominee n) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#E0E0E0"), 1, true),
                new EmptyBorder(15, 15, 15, 15)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        JPanel infoPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        infoPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("Nominee: " + n.getName());
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));

        JLabel relationLabel = new JLabel("Relationship: " + n.getRelationship());
        relationLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        relationLabel.setForeground(Color.DARK_GRAY);

        JLabel emailLabel = new JLabel("Email: " + (n.getEmail() != null ? n.getEmail() : "N/A"));
        emailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JLabel phoneLabel = new JLabel("Phone: " + (n.getPhone() != null ? n.getPhone() : "N/A"));
        phoneLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JLabel dobLabel = new JLabel("DOB: " + (n.getDateOfBirth() != null ? n.getDateOfBirth().toString() : "N/A"));
        dobLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        
        JLabel govtIdLabel = new JLabel("Govt ID: " + (n.getGovtId() != null ? n.getGovtId() : "N/A"));
        govtIdLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JLabel genderLabel = new JLabel("Gender: " + (n.getGender() != null ? n.getGender() : "N/A"));
        genderLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        infoPanel.add(titleLabel);
        infoPanel.add(relationLabel);
        infoPanel.add(emailLabel);
        infoPanel.add(phoneLabel);
        infoPanel.add(dobLabel);
        infoPanel.add(govtIdLabel);
        infoPanel.add(genderLabel);
        
        card.add(infoPanel, BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actionPanel.setBackground(Color.WHITE);

        JButton deleteBtn = new JButton("Delete");
        deleteBtn.setBackground(Color.decode("#DC3545"));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setFocusPainted(false);
        deleteBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to delete nominee: " + n.getName() + "?",
                    "Delete Nominee", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                nomineeDAO.deleteNominee(n.getNomineeId());
                authDAO.deleteLogin(n.getNomineeId(), "Nominee");
                loadNominees();
                loadAssets();
                JOptionPane.showMessageDialog(this, "Nominee deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        actionPanel.add(deleteBtn);
        card.add(actionPanel, BorderLayout.EAST);
        return card;
    }



    private void loadNotifications() {
        notificationsContainer.removeAll();
        List<Notification> list = notificationDAO.getNotificationsByRecipient(userId);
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

            User cu = userDAO.getUserById(userId);
            if (cu == null) return;
            AuthDAO.AuthResult ar = authDAO.authenticate(cu.getUsername(), currPass);
            if (ar == null || !"User".equals(ar.role) || ar.id != userId) {
                JOptionPane.showMessageDialog(dialog, "Incorrect current password.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (newPass.isEmpty() || !newPass.equals(confPass)) {
                JOptionPane.showMessageDialog(dialog, "New passwords do not match or are empty.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (authDAO.changePassword(userId, "User", newPass)) {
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
            userDAO.deleteUser(userId);
            authDAO.deleteLogin(userId, "User");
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