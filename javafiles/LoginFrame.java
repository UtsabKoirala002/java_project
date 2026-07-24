package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.manager.UserManager;
import com.campus.booking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Login screen of the application.
 * Features a clean card UI on a dark background, dynamic role auto-detection,
 * and input validation feedback.
 * Owned by Dev3 — GUI & Event Handling (Core Forms).
 */
public class LoginFrame extends JFrame {

    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JLabel lblRoleIndicator;
    private final JLabel lblError;
    private final JButton btnLogin;

    public LoginFrame() {
        setTitle("Campus Booking System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // Frame content pane on a dark background
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(0x12, 0x12, 0x12)); // Premium dark background
        setContentPane(mainPanel);

        // Form Card (White container in the middle)
        JPanel cardPanel = new JPanel();
        cardPanel.setLayout(new BoxLayout(cardPanel, BoxLayout.Y_AXIS));
        cardPanel.setBackground(UITheme.CARD_WHITE);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1),
                new EmptyBorder(25, 25, 25, 25)
        ));
        cardPanel.setPreferredSize(new Dimension(360, 310));
        cardPanel.setMaximumSize(new Dimension(360, 310));

        // Header Panel (Navy header strip)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UITheme.NAVY);
        headerPanel.setMaximumSize(new Dimension(360, 45));
        JLabel lblHeader = new JLabel("  Campus Booking System");
        lblHeader.setFont(UITheme.FONT_HEADER);
        lblHeader.setForeground(Color.WHITE);
        headerPanel.add(lblHeader, BorderLayout.CENTER);
        
        // Add Header to top
        cardPanel.add(headerPanel);
        cardPanel.add(Box.createVerticalStrut(15));

        // Username section
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UITheme.FONT_LABEL);
        lblUsername.setForeground(UITheme.TEXT_GREY);
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(lblUsername);
        cardPanel.add(Box.createVerticalStrut(5));

        txtUsername = new JTextField();
        txtUsername.setFont(UITheme.FONT_BODY);
        txtUsername.setMaximumSize(new Dimension(310, 30));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(txtUsername);
        cardPanel.add(Box.createVerticalStrut(10));

        // Password section
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(UITheme.FONT_LABEL);
        lblPassword.setForeground(UITheme.TEXT_GREY);
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(lblPassword);
        cardPanel.add(Box.createVerticalStrut(5));

        txtPassword = new JPasswordField();
        txtPassword.setFont(UITheme.FONT_BODY);
        txtPassword.setMaximumSize(new Dimension(310, 30));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(txtPassword);
        cardPanel.add(Box.createVerticalStrut(5));

        // Role Indicator
        lblRoleIndicator = new JLabel("Role: Guest (Enter username to detect)");
        lblRoleIndicator.setFont(UITheme.FONT_LABEL);
        lblRoleIndicator.setForeground(UITheme.TEXT_GREY);
        lblRoleIndicator.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(lblRoleIndicator);
        cardPanel.add(Box.createVerticalStrut(15));

        // Login Button
        btnLogin = new JButton("Login");
        btnLogin.setFont(UITheme.FONT_BUTTON);
        btnLogin.setBackground(UITheme.ACCENT_BLUE);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        btnLogin.setMaximumSize(new Dimension(310, 35));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(btnLogin);
        cardPanel.add(Box.createVerticalStrut(8));

        // Error message label
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_LABEL);
        lblError.setForeground(UITheme.STATUS_RED);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        cardPanel.add(lblError);

        mainPanel.add(cardPanel);

        // Listeners for dynamic role auto-detection
        txtUsername.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                detectRole();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                detectRole();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                detectRole();
            }
        });

        // Action listener for Login
        btnLogin.addActionListener(this::handleLogin);
        txtPassword.addActionListener(this::handleLogin);
    }

    private void detectRole() {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            lblRoleIndicator.setText("Role: Guest (Enter username to detect)");
            return;
        }

        UserManager um = AppContext.getInstance().getUserManager();
        boolean found = false;
        // Search user registry for username
        for (User u : AppContext.getInstance().getFileManager().loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                lblRoleIndicator.setText("Role: " + u.getRoleLabel());
                found = true;
                break;
            }
        }
        if (!found) {
            lblRoleIndicator.setText("Role: Guest (Unknown username)");
        }
    }

    private void handleLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText("Please enter both username and password.");
            return;
        }

        UserManager um = AppContext.getInstance().getUserManager();
        if (um.login(username, password)) {
            lblError.setText(" ");
            
            // Login successful, open Main Frame
            User loggedInUser = um.getCurrentUser();
            JOptionPane.showMessageDialog(this, "Welcome " + loggedInUser.getFullName() + " (" + loggedInUser.getRoleLabel() + ")!", "Login Successful", JOptionPane.INFORMATION_MESSAGE);
            
            // Open the MainFrame
            SwingUtilities.invokeLater(() -> {
                new MainFrame(loggedInUser).setVisible(true);
            });
            
            this.dispose();
        } else {
            lblError.setText("Invalid username or password.");
            txtPassword.setText("");
        }
    }
}
