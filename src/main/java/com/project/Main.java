package com.project;

import com.project.ui.LoginUI;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
            UIManager.put("ButtonUI", "javax.swing.plaf.basic.BasicButtonUI");
        } catch (Exception e) {
            e.printStackTrace();        }
        SwingUtilities.invokeLater(() -> {
            new LoginUI();
        });
    }
}