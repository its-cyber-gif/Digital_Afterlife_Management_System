package com.project.ui;

import com.project.dao.UserDAO;
import com.project.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.sql.Date;

public class RegisterUI extends JFrame {

    private UserDAO userDAO = new UserDAO();

    // Define Colors
    private Color darkBg = new Color(30, 39, 46); // #1E272E
    private Color textPrimary = Color.WHITE;
    private Color textSecondary = new Color(160, 165, 170); // #A0A5AA
    private Color accentBlue = new Color(9, 132, 227); // #0984E3
    private Color accentGreen = new Color(0, 184, 148);

    public RegisterUI() {
        setTitle("Digital Asset Management - Register");
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(darkBg);

        // Wrap everything in a padded container
        JPanel paddingContainer = new JPanel(new BorderLayout());
        paddingContainer.setBackground(darkBg);
        paddingContainer.setBorder(new EmptyBorder(30, 50, 30, 50));

        // --- TOP SECTION: TITLE & TABS ---
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setBackground(darkBg);

        JLabel mainTitle = new JLabel("User Registration");
        mainTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        mainTitle.setForeground(textPrimary);
        mainTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Mocked Tab row
        JPanel tabRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        tabRow.setBackground(darkBg);
        tabRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        tabRow.setBorder(new MatteBorder(0, 0, 1, 0, new Color(60, 70, 80))); // Separator line

        JLabel activeTab = new JLabel("  Profile Details  ");
        activeTab.setFont(new Font("Segoe UI", Font.BOLD, 14));
        activeTab.setForeground(accentGreen);
        activeTab.setBorder(new MatteBorder(0, 0, 3, 0, accentGreen)); // Active indicator

        tabRow.add(activeTab);

        topSection.add(mainTitle);
        topSection.add(Box.createVerticalStrut(25));
        topSection.add(tabRow);
        topSection.add(Box.createVerticalStrut(20));

        // --- MIDDLE SECTION: FORM GRID ---
        JPanel middleSection = new JPanel(new BorderLayout());
        middleSection.setBackground(darkBg);

        JLabel sectionTitle = new JLabel("Profile Information");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sectionTitle.setForeground(textPrimary);
        sectionTitle.setBorder(new EmptyBorder(0, 0, 20, 0));

        middleSection.add(sectionTitle, BorderLayout.NORTH);

        JPanel gridPanel = new JPanel(new GridLayout(0, 3, 40, 20));
        gridPanel.setBackground(darkBg);

        // Fields definitions
        JTextField nameField = createStyledTextField();
        JTextField emailField = createStyledTextField();
        JTextField phoneField = createStyledTextField();
        JTextField panField = createStyledTextField();
        JTextField dobField = createStyledTextField();
        JTextField userField = createStyledTextField();
        JPasswordField passField = createStyledPasswordField();

        // Add component pairs into grid (columns populate left-to-right, wrapping rows)
        gridPanel.add(createFieldContainer("Name*", nameField));
        gridPanel.add(createFieldContainer("Email ID*", emailField));
        gridPanel.add(createFieldContainer("Phone Number*", phoneField));

        gridPanel.add(createFieldContainer("PAN/Aadhaar*", panField));
        gridPanel.add(createFieldContainer("DOB (YYYY-MM-DD)*", dobField));
        gridPanel.add(createFieldContainer("Username*", userField));

        gridPanel.add(createFieldContainer("Password*", passField));

        JComboBox<String> genderCombo = new JComboBox<>(
                new String[] { "Male", "Female", "Other", "Prefer not to say" });
        genderCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        genderCombo.setBackground(Color.WHITE);
        genderCombo.setForeground(darkBg);

        gridPanel.add(createFieldContainer("Gender", genderCombo));

        // Filler cells to complete the 3x3 grid cleanly
        gridPanel.add(Box.createGlue());
        gridPanel.add(Box.createGlue());

        middleSection.add(gridPanel, BorderLayout.CENTER);

        // --- BOTTOM SECTION: ACTIONS ---
        JPanel bottomSection = new JPanel(new BorderLayout());
        bottomSection.setBackground(darkBg);
        bottomSection.setBorder(new EmptyBorder(30, 0, 0, 0));

        JLabel instructionText = new JLabel("Please note that all fields marked with an asterisk (*) are required.");
        instructionText.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        instructionText.setForeground(textSecondary);

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        buttonRow.setBackground(darkBg);

        JButton cancelBtn = new JButton("CANCEL");
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setBackground(new Color(170, 175, 180)); // Soft grey
        cancelBtn.setForeground(darkBg);
        cancelBtn.setFocusPainted(false);
        cancelBtn.setPreferredSize(new Dimension(120, 40));
        cancelBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        JButton continueBtn = new JButton("CONTINUE →");
        continueBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        continueBtn.setBackground(accentGreen);
        continueBtn.setForeground(Color.WHITE);
        continueBtn.setFocusPainted(false);
        continueBtn.setPreferredSize(new Dimension(140, 40));
        continueBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonRow.add(cancelBtn);
        buttonRow.add(continueBtn);

        bottomSection.add(instructionText, BorderLayout.WEST);
        bottomSection.add(buttonRow, BorderLayout.EAST);

        // --- ACTION LOGIC ---
        continueBtn.addActionListener(e -> {
            try {
                String name = nameField.getText();
                String pan = panField.getText();
                String email = emailField.getText();
                String phone = phoneField.getText();
                String username = userField.getText();
                String password = new String(passField.getPassword());
                String gender = (String) genderCombo.getSelectedItem();

                if (username.isEmpty() || password.isEmpty() || pan.isEmpty() || name.isEmpty()
                        || dobField.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill required fields", "Error",
                            JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Date dob = Date.valueOf(dobField.getText());

                User user = new User(0, name, dob, pan, email, phone, "Active", username, password, gender, null);
                boolean success = userDAO.addUser(user);

                if (success) {
                    JOptionPane.showMessageDialog(this, "Registration Successful!", "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    new LoginUI();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration Failed! Username or PAN might already exist.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, "Please use the format YYYY-MM-DD for Date of Birth.",
                        "Formatting Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error in Registration: " + ex.getMessage(), "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        cancelBtn.addActionListener(e -> {
            dispose();
            new LoginUI();
        });

        // --- ASSEMBLE ---
        paddingContainer.add(topSection, BorderLayout.NORTH);
        paddingContainer.add(middleSection, BorderLayout.CENTER);
        paddingContainer.add(bottomSection, BorderLayout.SOUTH);

        mainPanel.add(paddingContainer, BorderLayout.CENTER);
        add(mainPanel);
        setVisible(true);
    }

    private JPanel createFieldContainer(String labelText, JComponent field) {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.Y_AXIS));
        container.setBackground(darkBg);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(textPrimary);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);

        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        container.add(label);
        container.add(Box.createVerticalStrut(5));
        container.add(field);

        return container;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(43, 53, 62)); // Background box
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 70, 80), 1),
                new EmptyBorder(5, 10, 5, 10)));
        return field;
    }

    private JPasswordField createStyledPasswordField() {
        JPasswordField field = new JPasswordField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(43, 53, 62));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 70, 80), 1),
                new EmptyBorder(5, 10, 5, 10)));
        return field;
    }

    public static void main(String[] args) {
        new RegisterUI();
    }
}
