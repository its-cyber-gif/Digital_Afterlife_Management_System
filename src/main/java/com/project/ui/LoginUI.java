package com.project.ui;

import com.project.dao.AuthDAO;
import com.project.dao.AuthDAO.AuthResult;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class LoginUI extends JFrame {

    public LoginUI() {
        setTitle("Digital Asset Management - Login");
        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        // Define Colors
        Color darkBgForm = new Color(50, 60, 70, 240); // Lighter gray-blue with slight transparency
        Color textPrimary = Color.WHITE;
        Color textSecondary = new Color(160, 165, 170); // #A0A5AA
        Color accentBlue = new Color(9, 132, 227); // #0984E3

        // --- BACKGROUND PANEL ---
        JPanel backgroundPanel = new JPanel(new GridBagLayout()) {
            private Image bgImage;
            {
                try {
                    java.net.URL imgUrl = getClass().getResource("/images/digital.jpg");
                    if (imgUrl != null) {
                        bgImage = new ImageIcon(imgUrl).getImage();
                    } else {
                        System.out.println("Could not find /images/digital.jpg in classpath");
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (bgImage != null) {
                    g.drawImage(bgImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(15, 20, 25)); // Fallback color
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        // --- CENTERED FORM CONTAINER ---
        JPanel formContainer = new JPanel();
        formContainer.setLayout(new BoxLayout(formContainer, BoxLayout.Y_AXIS));
        formContainer.setBackground(darkBgForm);
        formContainer.setBorder(new EmptyBorder(50, 50, 50, 50));
        formContainer.setPreferredSize(new Dimension(420, 480));

        // Header
        JLabel welcomeLabel = new JLabel("Welcome Back");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        welcomeLabel.setForeground(textPrimary);
        welcomeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitleLabel = new JLabel("Enter your login credentials securely.");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(textSecondary);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Inputs
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLabel.setForeground(textPrimary);
        userLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JTextField userField = new JTextField();
        styleTextField(userField);

        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        passLabel.setForeground(textPrimary);
        passLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JPasswordField passField = new JPasswordField();
        styleTextField(passField);

        // Buttons
        JButton loginBtn = new JButton("Log In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setBackground(accentBlue);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        loginBtn.setPreferredSize(new Dimension(320, 45));
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Register Link
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0));
        registerPanel.setOpaque(false); // Make transparent to show form background
        registerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel dontHaveAccLabel = new JLabel("Don't Have An Account?");
        dontHaveAccLabel.setForeground(textSecondary);
        dontHaveAccLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        JLabel registerBtnLabel = new JLabel("Register Now.");
        registerBtnLabel.setForeground(accentBlue);
        registerBtnLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        registerBtnLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        registerBtnLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                new RegisterUI();
            }
        });

        registerPanel.add(dontHaveAccLabel);
        registerPanel.add(registerBtnLabel);

        // Assemble Form
        formContainer.add(Box.createVerticalGlue());
        formContainer.add(welcomeLabel);
        formContainer.add(Box.createVerticalStrut(10));
        formContainer.add(subtitleLabel);
        formContainer.add(Box.createVerticalStrut(30));
        
        // Wrap inputs in a panel that doesn't center its children to maintain left alignment
        JPanel inputsPanel = new JPanel();
        inputsPanel.setLayout(new BoxLayout(inputsPanel, BoxLayout.Y_AXIS));
        inputsPanel.setOpaque(false);
        inputsPanel.setMaximumSize(new Dimension(320, 150));
        inputsPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        inputsPanel.add(userLabel);
        inputsPanel.add(Box.createVerticalStrut(5));
        inputsPanel.add(userField);
        inputsPanel.add(Box.createVerticalStrut(20));
        inputsPanel.add(passLabel);
        inputsPanel.add(Box.createVerticalStrut(5));
        inputsPanel.add(passField);
        
        formContainer.add(inputsPanel);
        
        formContainer.add(Box.createVerticalStrut(30));
        formContainer.add(loginBtn);
        formContainer.add(Box.createVerticalStrut(20));
        formContainer.add(registerPanel);
        formContainer.add(Box.createVerticalGlue());

        // --- ACTION LOGIC ---
        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            if (username.isEmpty() || password.isEmpty()) {
                 JOptionPane.showMessageDialog(this, "Please enter both username and password", "Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }

            AuthDAO authDAO = new AuthDAO();
            AuthResult result = authDAO.authenticate(username, password);

            if (result != null) {
                dispose();
                switch (result.role) {
                    case "User":
                        new UserDashboardUI(result.id);
                        break;
                    case "Nominee":
                        new NomineeDashboardUI(result.id);
                        break;
                    case "Admin":
                        new AdminDashboardUI(result.id);
                        break;
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        backgroundPanel.add(formContainer);
        add(backgroundPanel);
        setVisible(true);
    }

    private void styleTextField(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setPreferredSize(new Dimension(320, 40));
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBackground(new Color(43, 53, 62)); // Slightly lighter than background
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(60, 70, 80), 1),
                new EmptyBorder(5, 10, 5, 10)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    public static void main(String[] args) {
        new LoginUI();
    }
}
