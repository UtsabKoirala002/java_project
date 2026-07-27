package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.model.Student;
import com.campus.booking.model.Staff;
import com.campus.booking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.regex.Pattern;

/**
 * Modern Registration Screen - Centered with Light Theme
 */
public class SignupFrame extends JFrame {

    private JTextField txtUserId;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JPasswordField txtConfirmPassword;
    private JTextField txtFullName;
    private JTextField txtRoleData;
    private JComboBox<String> cboRole;
    private JLabel lblRoleData;
    private JLabel lblError;
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");

    public SignupFrame() {
        initializeFrame();
        initializeUI();
    }

    private void initializeFrame() {
        setTitle("Campus Booking System - Register");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 700);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        
        // Set background color
        getContentPane().setBackground(UITheme.BG_PRIMARY);
        setContentPane(createBackgroundPanel());
    }

    private JPanel createBackgroundPanel() {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Dark gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0, UITheme.BG_PRIMARY,
                    getWidth(), getHeight(), UITheme.BG_SECONDARY
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
        panel.setLayout(new GridBagLayout());
        return panel;
    }

    private void initializeUI() {
        JPanel mainPanel = (JPanel) getContentPane();

        JPanel cardPanel = createSignupCard();
        
        GridBagConstraints gbcCard = new GridBagConstraints();
        gbcCard.gridx = 0;
        gbcCard.gridy = 0;
        gbcCard.anchor = GridBagConstraints.CENTER;
        mainPanel.add(cardPanel, gbcCard);
    }

    private JPanel createSignupCard() {
        // Main card with white background
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(UITheme.BG_CARD);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                
                g2d.dispose();
            }
        };
        
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(420, 660));
        card.setMaximumSize(new Dimension(420, 660));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(32, 32, 32, 32));
        card.setBackground(UITheme.BG_CARD);

        // Header
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblIcon = new JLabel("📝") {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(79, 70, 229, 40));
                g2d.fillOval(0, 0, 56, 56);
                g2d.dispose();
            }
        };
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        lblIcon.setForeground(UITheme.PRIMARY);
        lblIcon.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblIcon.setBorder(new EmptyBorder(0, 0, 10, 0));
        headerPanel.add(lblIcon);
        
        JLabel lblTitle = new JLabel("Create Account");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitle.setBorder(new EmptyBorder(0, 0, 6, 0));
        headerPanel.add(lblTitle);
        
        JLabel lblSubtitle = new JLabel("Join the Campus Booking System");
        lblSubtitle.setFont(UITheme.FONT_BODY);
        lblSubtitle.setForeground(UITheme.TEXT_SECONDARY);
        lblSubtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitle.setBorder(new EmptyBorder(0, 0, 20, 0));
        headerPanel.add(lblSubtitle);
        
        card.add(headerPanel);

        // Role selection
        JPanel pnlRole = new JPanel();
        pnlRole.setOpaque(false);
        pnlRole.setLayout(new BoxLayout(pnlRole, BoxLayout.Y_AXIS));
        pnlRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblRole = new JLabel("Account Type");
        lblRole.setFont(UITheme.FONT_LABEL);
        lblRole.setForeground(UITheme.TEXT_SECONDARY);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRole.add(lblRole);
        pnlRole.add(Box.createVerticalStrut(6));
        
        cboRole = new JComboBox<>(new String[]{"Student", "Staff"});
        cboRole.setFont(UITheme.FONT_BODY);
        cboRole.setBackground(UITheme.BG_PRIMARY);
        cboRole.setForeground(UITheme.TEXT_PRIMARY);
        cboRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cboRole.setAlignmentX(Component.LEFT_ALIGNMENT);
        cboRole.addActionListener(e -> updateRoleDataLabel());
        pnlRole.add(cboRole);
        
        card.add(pnlRole);
        card.add(Box.createVerticalStrut(12));

        // User ID
        JPanel pnlUserId = new JPanel();
        pnlUserId.setOpaque(false);
        pnlUserId.setLayout(new BoxLayout(pnlUserId, BoxLayout.Y_AXIS));
        pnlUserId.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblUserId = new JLabel("User ID");
        lblUserId.setFont(UITheme.FONT_LABEL);
        lblUserId.setForeground(UITheme.TEXT_SECONDARY);
        lblUserId.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUserId.add(lblUserId);
        pnlUserId.add(Box.createVerticalStrut(6));
        
        txtUserId = UIUtils.createTextField("Enter user ID");
        txtUserId.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUserId.add(txtUserId);
        
        card.add(pnlUserId);
        card.add(Box.createVerticalStrut(12));

        // Full Name
        JPanel pnlFullName = new JPanel();
        pnlFullName.setOpaque(false);
        pnlFullName.setLayout(new BoxLayout(pnlFullName, BoxLayout.Y_AXIS));
        pnlFullName.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblFullName = new JLabel("Full Name");
        lblFullName.setFont(UITheme.FONT_LABEL);
        lblFullName.setForeground(UITheme.TEXT_SECONDARY);
        lblFullName.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFullName.add(lblFullName);
        pnlFullName.add(Box.createVerticalStrut(6));
        
        txtFullName = UIUtils.createTextField("Enter full name");
        txtFullName.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlFullName.add(txtFullName);
        
        card.add(pnlFullName);
        card.add(Box.createVerticalStrut(12));

        // Username
        JPanel pnlUsername = new JPanel();
        pnlUsername.setOpaque(false);
        pnlUsername.setLayout(new BoxLayout(pnlUsername, BoxLayout.Y_AXIS));
        pnlUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UITheme.FONT_LABEL);
        lblUsername.setForeground(UITheme.TEXT_SECONDARY);
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUsername.add(lblUsername);
        pnlUsername.add(Box.createVerticalStrut(6));
        
        txtUsername = UIUtils.createTextField("Enter username");
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUsername.add(txtUsername);
        
        card.add(pnlUsername);
        card.add(Box.createVerticalStrut(12));

        // Role-specific data
        JPanel pnlRoleData = new JPanel();
        pnlRoleData.setOpaque(false);
        pnlRoleData.setLayout(new BoxLayout(pnlRoleData, BoxLayout.Y_AXIS));
        pnlRoleData.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        lblRoleData = new JLabel("Student Number");
        lblRoleData.setFont(UITheme.FONT_LABEL);
        lblRoleData.setForeground(UITheme.TEXT_SECONDARY);
        lblRoleData.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRoleData.add(lblRoleData);
        pnlRoleData.add(Box.createVerticalStrut(6));
        
        txtRoleData = UIUtils.createTextField("Enter student number or department");
        txtRoleData.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlRoleData.add(txtRoleData);
        
        card.add(pnlRoleData);
        card.add(Box.createVerticalStrut(12));

        // Password
        JPanel pnlPassword = new JPanel();
        pnlPassword.setOpaque(false);
        pnlPassword.setLayout(new BoxLayout(pnlPassword, BoxLayout.Y_AXIS));
        pnlPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(UITheme.FONT_LABEL);
        lblPassword.setForeground(UITheme.TEXT_SECONDARY);
        lblPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlPassword.add(lblPassword);
        pnlPassword.add(Box.createVerticalStrut(6));
        
        txtPassword = UIUtils.createPasswordField("Enter password");
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlPassword.add(txtPassword);
        
        card.add(pnlPassword);
        card.add(Box.createVerticalStrut(12));

        // Confirm Password
        JPanel pnlConfirmPassword = new JPanel();
        pnlConfirmPassword.setOpaque(false);
        pnlConfirmPassword.setLayout(new BoxLayout(pnlConfirmPassword, BoxLayout.Y_AXIS));
        pnlConfirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblConfirmPassword = new JLabel("Confirm Password");
        lblConfirmPassword.setFont(UITheme.FONT_LABEL);
        lblConfirmPassword.setForeground(UITheme.TEXT_SECONDARY);
        lblConfirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlConfirmPassword.add(lblConfirmPassword);
        pnlConfirmPassword.add(Box.createVerticalStrut(6));
        
        txtConfirmPassword = UIUtils.createPasswordField("Confirm password");
        txtConfirmPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlConfirmPassword.add(txtConfirmPassword);
        
        card.add(pnlConfirmPassword);
        card.add(Box.createVerticalStrut(16));

        // Error message
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_CAPTION);
        lblError.setForeground(UITheme.ERROR);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setBorder(new EmptyBorder(0, 0, 15, 0));
        card.add(lblError);

        // Sign up button
        JButton btnSignup = new JButton("Create Account") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bg = getModel().isPressed() ? UITheme.PRIMARY_DARK :
                           getModel().isRollover() ? UITheme.PRIMARY_LIGHT : UITheme.PRIMARY;
                
                g2d.setColor(bg);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        btnSignup.setFont(UITheme.FONT_BUTTON);
        btnSignup.setForeground(Color.WHITE);
        btnSignup.setOpaque(false);
        btnSignup.setFocusPainted(false);
        btnSignup.setBorderPainted(false);
        btnSignup.setContentAreaFilled(false);
        btnSignup.setBackground(UITheme.PRIMARY);
        btnSignup.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSignup.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        btnSignup.setPreferredSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        btnSignup.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSignup.addActionListener(this::handleSignup);
        card.add(btnSignup);
        card.add(Box.createVerticalStrut(15));

        // Login link
        JPanel pnlLoginLink = new JPanel();
        pnlLoginLink.setOpaque(false);
        pnlLoginLink.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlLoginLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblAlready = new JLabel("Already have an account? ");
        lblAlready.setFont(UITheme.FONT_BODY);
        lblAlready.setForeground(UITheme.TEXT_SECONDARY);
        
        JLabel lblLogin = new JLabel("Sign In");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, UITheme.FONT_BODY.getSize()));
        lblLogin.setForeground(UITheme.PRIMARY);
        lblLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblLogin.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                lblLogin.setText("<u>Sign In</u>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                lblLogin.setText("Sign In");
            }
        });
        
        pnlLoginLink.add(lblAlready);
        pnlLoginLink.add(lblLogin);
        card.add(pnlLoginLink);

        return card;
    }

    private void updateRoleDataLabel() {
        String role = (String) cboRole.getSelectedItem();
        if ("Student".equals(role)) {
            lblRoleData.setText("Student Number");
        } else {
            lblRoleData.setText("Department");
        }
    }

    private void handleSignup(ActionEvent e) {
        String userId = txtUserId.getText().trim();
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String confirmPassword = new String(txtConfirmPassword.getPassword());
        String fullName = txtFullName.getText().trim();
        String roleData = txtRoleData.getText().trim();
        String role = (String) cboRole.getSelectedItem();

        if (validateForm(userId, username, password, confirmPassword, fullName, roleData, role)) {
            String hashedPassword = User.hash(password);
            
            User newUser;
            if ("Student".equals(role)) {
                newUser = new Student(userId, username, hashedPassword, fullName, roleData);
            } else {
                newUser = new Staff(userId, username, hashedPassword, fullName, roleData);
            }
            
            com.campus.booking.persistence.FileManager fm = AppContext.getInstance().getFileManager();
            java.util.List<User> users = fm.loadUsers();
            users.add(newUser);
            fm.saveUsers(users);
            
            lblError.setText("Account created successfully!");
            lblError.setForeground(new Color(34, 197, 94));
            
            txtUserId.setText("");
            txtUsername.setText("");
            txtPassword.setText("");
            txtConfirmPassword.setText("");
            txtFullName.setText("");
            txtRoleData.setText("");
            
            Timer timer = new Timer(1500, null);
            timer.addActionListener(evt -> {
                dispose();
                LoginFrame loginFrame = new LoginFrame();
                loginFrame.setVisible(true);
                timer.stop();
            });
            timer.setRepeats(false);
            timer.start();
        }
    }

    private boolean validateForm(String userId, String username, String password, 
                                  String confirmPassword, String fullName, String roleData, String role) {
        if (userId.isEmpty() || username.isEmpty() || password.isEmpty() || 
            fullName.isEmpty() || roleData.isEmpty()) {
            showError("All fields are required.");
            return false;
        }
        
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            showError("Username must be 3-20 characters (letters, numbers, underscore).");
            return false;
        }
        
        if (password.length() < 6) {
            showError("Password must be at least 6 characters.");
            return false;
        }
        
        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match.");
            return false;
        }
        
        return true;
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setForeground(UITheme.ERROR);
    }
}
