package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.manager.UserManager;
import com.campus.booking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Modern Login Screen with gradient background, floating card design,
 * smooth animations, and professional styling.
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblRoleIndicator;
    private JLabel lblError;
    private JButton btnLogin;
    private JLabel lblWelcome;
    
    private final AtomicBoolean isAnimating = new AtomicBoolean(false);

    public LoginFrame() {
        initializeFrame();
        initializeUI();
        setupAnimations();
    }

    private void initializeFrame() {
        setTitle("Campus Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        
        // Make the window rounded (only if supported)
        try {
            setShape(new RoundRectangle2D.Double(0, 0, 520, 620, 16, 16));
        } catch (Exception e) {
            // Rounded windows not supported, continue with rectangular
        }
    }

    private void initializeUI() {
        // Main container with gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                
                // Gradient background (dark navy to purple-ish)
                GradientPaint gp = new GradientPaint(
                    0, 0, new Color(0x0F, 0x17, 0x2A),
                    getWidth(), getHeight(), new Color(0x1A, 0x0F, 0x2E)
                );
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Subtle grid pattern overlay
                g2d.setColor(new Color(255, 255, 255, 8));
                for (int x = 0; x < getWidth(); x += 40) {
                    for (int y = 0; y < getHeight(); y += 40) {
                        g2d.fillRect(x, y, 1, 1);
                    }
                }
                
                // Decorative gradient circles
                GradientPaint circle1 = new GradientPaint(
                    50, 50, new Color(0x4F, 0x46, 0xE5, 30),
                    150, 150, new Color(0x4F, 0x46, 0xE5, 0)
                );
                g2d.setPaint(circle1);
                g2d.fillOval(-50, -50, 200, 200);
                
                GradientPaint circle2 = new GradientPaint(
                    450, 500, new Color(0x7C, 0x3A, 0xED, 25),
                    350, 400, new Color(0x7C, 0x3A, 0xED, 0)
                );
                g2d.setPaint(circle2);
                g2d.fillOval(300, 400, 200, 200);
                
                g2d.dispose();
            }
        };
        mainPanel.setLayout(new GridBagLayout());
        setContentPane(mainPanel);

        // Close button
        JButton btnClose = new JButton(UIUtils.Icons.X);
        btnClose.setFont(UITheme.FONT_BUTTON);
        btnClose.setForeground(UITheme.TEXT_MUTED);
        btnClose.setBackground(new Color(0, 0, 0, 0));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> {
            animateAndExit();
        });
        
        GridBagConstraints gbcClose = new GridBagConstraints();
        gbcClose.gridx = 0;
        gbcClose.gridy = 0;
        gbcClose.anchor = GridBagConstraints.NORTHEAST;
        gbcClose.insets = new Insets(15, 0, 0, 15);
        mainPanel.add(btnClose, gbcClose);

        // Card panel
        JPanel cardPanel = createLoginCard();
        
        GridBagConstraints gbcCard = new GridBagConstraints();
        gbcCard.gridx = 0;
        gbcCard.gridy = 0;
        gbcCard.anchor = GridBagConstraints.CENTER;
        mainPanel.add(cardPanel, gbcCard);
    }

    private JPanel createLoginCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow effect
                g2d.setColor(new Color(0, 0, 0, 50));
                g2d.fill(new RoundRectangle2D.Double(4, 4, getWidth() - 4, getHeight() - 4, 20, 20));
                
                // Card background
                g2d.setColor(UITheme.BG_CARD);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 4, getHeight() - 4, 20, 20));
                
                // Border
                g2d.setColor(UITheme.BORDER_LIGHT);
                g2d.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 5, getHeight() - 5, 20, 20));
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 480));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 35, 30, 35));

        // Header with icon
        JPanel headerPanel = new JPanel();
        headerPanel.setOpaque(false);
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        // Logo/Icon
        JLabel lblIcon = new JLabel(UIUtils.Icons.BOOKING) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Icon background circle
                g2d.setColor(new Color(0x4F, 0x46, 0xE5, 40));
                g2d.fillOval(0, 0, 56, 56);
                
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        lblIcon.setForeground(UITheme.PRIMARY);
        lblIcon.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblIcon.setBorder(new EmptyBorder(0, 0, 0, 0));
        headerPanel.add(lblIcon);
        
        // Title
        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblTitle.setBorder(new EmptyBorder(15, 0, 0, 0));
        headerPanel.add(lblTitle);
        
        // Subtitle
        lblWelcome = new JLabel("Sign in to Campus Booking System");
        lblWelcome.setFont(UITheme.FONT_BODY);
        lblWelcome.setForeground(UITheme.TEXT_SECONDARY);
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblWelcome.setBorder(new EmptyBorder(5, 0, 0, 0));
        headerPanel.add(lblWelcome);
        
        card.add(headerPanel);
        card.add(Box.createVerticalStrut(35));

        // Username field
        JPanel pnlUsername = new JPanel();
        pnlUsername.setOpaque(false);
        pnlUsername.setLayout(new BoxLayout(pnlUsername, BoxLayout.Y_AXIS));
        pnlUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UITheme.FONT_LABEL);
        lblUsername.setForeground(UITheme.TEXT_SECONDARY);
        lblUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUsername.add(lblUsername);
        pnlUsername.add(Box.createVerticalStrut(8));
        
        txtUsername = UIUtils.createTextField("Enter your username");
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        pnlUsername.add(txtUsername);
        
        card.add(pnlUsername);
        card.add(Box.createVerticalStrut(20));

        // Password field
        JPanel pnlPassword = new JPanel();
        pnlPassword.setOpaque(false);
        pnlPassword.setLayout(new BoxLayout(pnlPassword, BoxLayout.Y_AXIS));
        pnlPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblPasswordLabel = new JLabel("Password");
        lblPasswordLabel.setFont(UITheme.FONT_LABEL);
        lblPasswordLabel.setForeground(UITheme.TEXT_SECONDARY);
        lblPasswordLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlPassword.add(lblPasswordLabel);
        pnlPassword.add(Box.createVerticalStrut(8));
        
        txtPassword = UIUtils.createPasswordField("Enter your password");
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        pnlPassword.add(txtPassword);
        
        card.add(pnlPassword);
        card.add(Box.createVerticalStrut(12));

        // Role indicator with modern styling
        lblRoleIndicator = new JLabel(" ");
        lblRoleIndicator.setFont(UITheme.FONT_CAPTION);
        lblRoleIndicator.setForeground(UITheme.TEXT_MUTED);
        lblRoleIndicator.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblRoleIndicator);
        card.add(Box.createVerticalStrut(25));

        // Login button
        btnLogin = new JButton("Sign In") {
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
        
        btnLogin.setFont(UITheme.FONT_BUTTON);
        btnLogin.setForeground(UITheme.TEXT_PRIMARY);
        btnLogin.setOpaque(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorder(new EmptyBorder(0, 0, 0, 0));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT + 4));
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(15));

        // Error message
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_CAPTION);
        lblError.setForeground(UITheme.ERROR);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblError);

        // Setup listeners
        setupListeners();

        return card;
    }

    private void setupListeners() {
        // Document listener for role detection
        txtUsername.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { detectRole(); }
            @Override
            public void removeUpdate(DocumentEvent e) { detectRole(); }
            @Override
            public void changedUpdate(DocumentEvent e) { detectRole(); }
        });

        // Login action listeners
        btnLogin.addActionListener(this::handleLogin);
        txtPassword.addActionListener(this::handleLogin);

        // Focus listeners for visual feedback
        txtUsername.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                txtUsername.selectAll();
            }
        });
        
        txtPassword.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                txtPassword.selectAll();
            }
        });
    }

    private void setupAnimations() {
        // Fade in animation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                UIUtils.fadeIn(LoginFrame.this, 300);
            }
        });
    }

    private void detectRole() {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            lblRoleIndicator.setText(" ");
            return;
        }

        UserManager um = AppContext.getInstance().getUserManager();
        boolean found = false;
        
        for (User u : AppContext.getInstance().getFileManager().loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                String roleText = String.format("✓ Recognized as %s", u.getRoleLabel());
                lblRoleIndicator.setText(roleText);
                lblRoleIndicator.setForeground(UITheme.SUCCESS);
                found = true;
                break;
            }
        }
        
        if (!found) {
            lblRoleIndicator.setText("✗ User not found");
            lblRoleIndicator.setForeground(UITheme.TEXT_MUTED);
        }
    }

    private void handleLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please enter both username and password.");
            shakeCard();
            return;
        }

        UserManager um = AppContext.getInstance().getUserManager();
        
        if (um.login(username, password)) {
            lblError.setText(" ");
            
            User loggedInUser = um.getCurrentUser();
            
            // Animate transition
            animateLoginSuccess(() -> {
                SwingUtilities.invokeLater(() -> {
                    MainFrame mainFrame = new MainFrame(loggedInUser);
                    mainFrame.setVisible(true);
                    LoginFrame.this.dispose();
                });
            });
        } else {
            showError("Invalid username or password.");
            txtPassword.setText("");
            shakeCard();
        }
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setForeground(UITheme.ERROR);
    }

    private void shakeCard() {
        final JPanel card = (JPanel) ((JPanel) getContentPane().getComponent(0)).getComponent(1);
        final Point originalLocation = card.getLocation();
        
        Timer shakeTimer = new Timer(50, null);
        final int[] shakeCount = {0};
        
        shakeTimer.addActionListener(e -> {
            int offset = (shakeCount[0] % 2 == 0) ? 5 : -5;
            card.setLocation(originalLocation.x + offset, originalLocation.y);
            shakeCount[0]++;
            
            if (shakeCount[0] >= 6) {
                card.setLocation(originalLocation);
                shakeTimer.stop();
            }
        });
        
        shakeTimer.start();
    }

    private void animateLoginSuccess(Runnable onComplete) {
        UIUtils.fadeOut(this, 200, onComplete);
    }

    private void animateAndExit() {
        UIUtils.fadeOut(this, 200, () -> {
            dispose();
            System.exit(0);
        });
    }
}
