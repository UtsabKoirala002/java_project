package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.manager.AuthenticationManager;
import com.campus.booking.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern Light Theme Login Screen - Left Aligned
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JLabel lblRoleIndicator;
    private JLabel lblError;
    private JButton btnLogin;
    private JLabel lblWelcome;
    private JPanel pnlRoleIndicator;
    private JPanel pnlButton;
    private JPanel pnlError;
    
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
                
                g2d.setColor(UITheme.BG_CARD);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
                
                g2d.dispose();
            }
        };
        
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 480));
        card.setMaximumSize(new Dimension(380, 480));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(36, 36, 36, 36));
        card.setBackground(UITheme.BG_CARD);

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
                g2d.setColor(new Color(79, 70, 229, 40));
                g2d.fillOval(0, 0, 56, 56);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 28));
        lblIcon.setForeground(UITheme.PRIMARY);
        lblIcon.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(lblIcon);
        
        // Title
        JLabel lblTitle = new JLabel("Welcome Back");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(lblTitle);
        
        // Subtitle
        lblWelcome = new JLabel("Sign in to Campus Booking System");
        lblWelcome.setFont(UITheme.FONT_BODY);
        lblWelcome.setForeground(UITheme.TEXT_SECONDARY);
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        headerPanel.add(lblWelcome);
        
        card.add(headerPanel);

        // Username field with left-aligned label
        JPanel pnlUsername = new JPanel();
        pnlUsername.setOpaque(false);
        pnlUsername.setLayout(new BoxLayout(pnlUsername, BoxLayout.Y_AXIS));
        pnlUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(UITheme.FONT_LABEL);
        lblUsername.setForeground(UITheme.TEXT_SECONDARY);
        pnlUsername.add(lblUsername);
        pnlUsername.add(Box.createVerticalStrut(8));
        
        txtUsername = UIUtils.createTextField("Enter your username");
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlUsername.add(txtUsername);
        
        card.add(pnlUsername);
        card.add(Box.createVerticalStrut(16));

        // Password field with left-aligned label
        JPanel pnlPassword = new JPanel();
        pnlPassword.setOpaque(false);
        pnlPassword.setLayout(new BoxLayout(pnlPassword, BoxLayout.Y_AXIS));
        pnlPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblPasswordLabel = new JLabel("Password");
        lblPasswordLabel.setFont(UITheme.FONT_LABEL);
        lblPasswordLabel.setForeground(UITheme.TEXT_SECONDARY);
        pnlPassword.add(lblPasswordLabel);
        pnlPassword.add(Box.createVerticalStrut(8));
        
        txtPassword = UIUtils.createPasswordField("Enter your password");
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlPassword.add(txtPassword);
        
        card.add(pnlPassword);
        card.add(Box.createVerticalStrut(12));

        // Role indicator - left aligned
        pnlRoleIndicator = new JPanel();
        pnlRoleIndicator.setOpaque(false);
        pnlRoleIndicator.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlRoleIndicator.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        lblRoleIndicator = new JLabel(" ");
        lblRoleIndicator.setFont(UITheme.FONT_CAPTION);
        lblRoleIndicator.setForeground(UITheme.TEXT_MUTED);
        pnlRoleIndicator.add(lblRoleIndicator);
        
        card.add(pnlRoleIndicator);
        card.add(Box.createVerticalStrut(20));

        // Login button - full width
        pnlButton = new JPanel();
        pnlButton.setOpaque(false);
        pnlButton.setLayout(new BoxLayout(pnlButton, BoxLayout.Y_AXIS));
        pnlButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        btnLogin = new JButton("Sign In") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Fill entire component area for full-width appearance
                g2d.setColor(getBackground());
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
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
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBackground(UITheme.PRIMARY);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setPreferredSize(new Dimension(0, UITheme.BUTTON_HEIGHT));
        pnlButton.add(btnLogin);
        
        card.add(pnlButton);
        card.add(Box.createVerticalStrut(15));

        // Error message - left aligned
        pnlError = new JPanel();
        pnlError.setOpaque(false);
        pnlError.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlError.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_CAPTION);
        lblError.setForeground(UITheme.ERROR);
        pnlError.add(lblError);
        
        card.add(pnlError);

        // Register link - left aligned
        JPanel pnlRegisterLink = new JPanel();
        pnlRegisterLink.setOpaque(false);
        pnlRegisterLink.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 0));
        pnlRegisterLink.setAlignmentX(Component.LEFT_ALIGNMENT);
        
        JLabel lblNoAccount = new JLabel("Don't have an account? ");
        lblNoAccount.setFont(UITheme.FONT_BODY);
        lblNoAccount.setForeground(UITheme.TEXT_SECONDARY);
        
        JLabel lblRegister = new JLabel("Register");
        lblRegister.setFont(new Font("Segoe UI", Font.BOLD, UITheme.FONT_BODY.getSize()));
        lblRegister.setForeground(UITheme.PRIMARY);
        lblRegister.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblRegister.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
                SignupFrame signupFrame = new SignupFrame();
                signupFrame.setVisible(true);
            }
            
            @Override
            public void mouseEntered(MouseEvent e) {
                lblRegister.setText("<u>Register</u>");
            }
            
            @Override
            public void mouseExited(MouseEvent e) {
                lblRegister.setText("Register");
            }
        });
        
        pnlRegisterLink.add(lblNoAccount);
        pnlRegisterLink.add(lblRegister);
        card.add(pnlRegisterLink);

        // Setup listeners
        setupListeners();

        return card;
    }

    private void setupListeners() {
        txtUsername.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { detectRole(); }
            @Override
            public void removeUpdate(DocumentEvent e) { detectRole(); }
            @Override
            public void changedUpdate(DocumentEvent e) { detectRole(); }
        });

        btnLogin.addActionListener(this::handleLogin);
        txtPassword.addActionListener(this::handleLogin);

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
            pnlRoleIndicator.remove(lblRoleIndicator);
            lblRoleIndicator = new JLabel(" ");
            lblRoleIndicator.setFont(UITheme.FONT_CAPTION);
            lblRoleIndicator.setForeground(UITheme.TEXT_MUTED);
            pnlRoleIndicator.add(lblRoleIndicator);
            pnlRoleIndicator.revalidate();
            pnlRoleIndicator.repaint();
            return;
        }

        AuthenticationManager um = AppContext.getInstance().getAuthenticationManager();
        boolean found = false;
        
        for (User u : AppContext.getInstance().getFileManager().loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) {
                pnlRoleIndicator.remove(lblRoleIndicator);
                String roleText = String.format("\u2713 Recognized as %s", u.getRoleLabel());
                lblRoleIndicator = new JLabel(roleText);
                lblRoleIndicator.setFont(UITheme.FONT_CAPTION);
                lblRoleIndicator.setForeground(UITheme.SUCCESS);
                pnlRoleIndicator.add(lblRoleIndicator);
                pnlRoleIndicator.revalidate();
                pnlRoleIndicator.repaint();
                found = true;
                break;
            }
        }
        
        if (!found) {
            pnlRoleIndicator.remove(lblRoleIndicator);
            lblRoleIndicator = new JLabel("\u2717 User not found");
            lblRoleIndicator.setFont(UITheme.FONT_CAPTION);
            lblRoleIndicator.setForeground(UITheme.TEXT_MUTED);
            pnlRoleIndicator.add(lblRoleIndicator);
            pnlRoleIndicator.revalidate();
            pnlRoleIndicator.repaint();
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

        AuthenticationManager um = AppContext.getInstance().getAuthenticationManager();
        
        if (um.login(username, password)) {
            lblError.setText(" ");
            
            User loggedInUser = um.getCurrentUser();
            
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
        pnlError.remove(lblError);
        lblError = new JLabel(message);
        lblError.setFont(UITheme.FONT_CAPTION);
        lblError.setForeground(UITheme.ERROR);
        pnlError.add(lblError);
        pnlError.revalidate();
        pnlError.repaint();
    }

    private void shakeCard() {
        final JPanel card = (JPanel) ((JPanel) getContentPane().getComponent(0)).getComponent(0);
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
}
