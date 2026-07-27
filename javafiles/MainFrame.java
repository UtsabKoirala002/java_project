package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.exception.InvalidBookingDurationException;
import com.campus.booking.exception.ResourceUnavailableException;
import com.campus.booking.exception.UnauthorizedAccessException;
import com.campus.booking.manager.BookingManager;
import com.campus.booking.manager.ResourceManager;
import com.campus.booking.manager.AuthenticationManager;
import com.campus.booking.model.*;
import com.campus.booking.util.BikramSambatDate;
import com.campus.booking.persistence.FileManager;
import com.campus.booking.gui.components.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modern Main Application Window with dashboard layout, 
 * animated transitions, and professional styling.
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final AuthenticationManager userManager;
    private final BookingManager bookingManager;
    private final ResourceManager<Resource> resourceStore;
    private final ResourceManager<Booking> bookingStore;

    private ModernTabbedPane tabbedPane;
    private JLabel lblStatus;

    // Tables
    private ModernTable tblResources;
    private ModernTable tblMyBookings;
    private ModernTable tblAllBookings;
    private ModernTable tblAllResources;
    private ModernTable tblAllUsers;
    private JTextArea txtAreaLogs;

    // Dashboard cards
    private DashboardCard cardTotalResources;
    private DashboardCard cardPendingBookings;
    private DashboardCard cardActiveBookings;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        this.userManager = AppContext.getInstance().getAuthenticationManager();
        this.bookingManager = AppContext.getInstance().getBookingManager();
        this.resourceStore = AppContext.getInstance().getResourceStore();
        this.bookingStore = AppContext.getInstance().getBookingStore();

        initializeFrame();
        initializeUI();
        setupKeyboardShortcuts();
        
        // Fade in animation
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                UIUtils.fadeIn(MainFrame.this, 250);
            }
        });
    }

    private void initializeFrame() {
        setTitle("Campus Booking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
    }

    private void initializeUI() {
        // Main container
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UITheme.BG_PRIMARY);
        setContentPane(mainPanel);

        // Header
        mainPanel.add(createHeader(), BorderLayout.NORTH);

        // Tab content
        tabbedPane = new ModernTabbedPane();
        
        // Add tabs based on role
        tabbedPane.addTab("Dashboard", createDashboardPanel());
        tabbedPane.addTab("Browse Resources", createResourceListingPanel());

        if (currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING)) {
            tabbedPane.addTab("Bookings", createManageBookingsPanel());
            tabbedPane.addTab("Resources", createManageResourcesPanel());
            tabbedPane.addTab("Users", createManageUsersPanel());
            tabbedPane.addTab("Reports", createReportsPanel());
            tabbedPane.addTab("Logs", createSystemLogsPanel());
        } else {
            tabbedPane.addTab("My Bookings", createMyBookingsPanel());
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        // Status bar
        mainPanel.add(createStatusBar(), BorderLayout.SOUTH);
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.BG_SECONDARY);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 70));

        // Left - Logo and title
        JPanel pnlLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlLeft.setOpaque(false);

        JLabel lblLogo = new JLabel(UIUtils.Icons.BOOKING) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(UITheme.PRIMARY.getRed(), UITheme.PRIMARY.getGreen(), 
                                       UITheme.PRIMARY.getBlue(), 40));
                g2d.fillOval(0, 0, 40, 40);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        lblLogo.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblLogo.setForeground(UITheme.PRIMARY);
        pnlLeft.add(lblLogo);

        JLabel lblTitle = new JLabel("Campus Booking System");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        pnlLeft.add(lblTitle);

        header.add(pnlLeft, BorderLayout.WEST);

        // Right - User info and logout
        JPanel pnlRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlRight.setOpaque(false);

        // Role badge - styled for dark theme with accent color
        JLabel lblRole = new JLabel(currentUser.getRoleLabel(), SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(UITheme.PRIMARY.getRed(), UITheme.PRIMARY.getGreen(), 
                                       UITheme.PRIMARY.getBlue(), 60));
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
                g2.setColor(new Color(UITheme.PRIMARY.getRed(), UITheme.PRIMARY.getGreen(), 
                                       UITheme.PRIMARY.getBlue(), 120));
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblRole.setForeground(UITheme.PRIMARY_LIGHT);
        lblRole.setOpaque(false);
        lblRole.setBorder(new EmptyBorder(6, 14, 6, 14));
        pnlRight.add(lblRole);

        JLabel lblUser = new JLabel(currentUser.getFullName());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblUser.setForeground(UITheme.TEXT_PRIMARY);
        pnlRight.add(lblUser);

        JButton btnLogout = UIUtils.createOutlineButton("Logout");
        btnLogout.addActionListener(e -> handleLogout());
        pnlRight.add(btnLogout);

        header.add(pnlRight, BorderLayout.EAST);

        return header;
    }

    private JPanel createStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UITheme.BG_SECONDARY);
        statusBar.setBorder(new EmptyBorder(8, 24, 8, 24));
        statusBar.setPreferredSize(new Dimension(statusBar.getPreferredSize().width, 32));

        lblStatus = new JLabel("Ready");
        lblStatus.setFont(UITheme.FONT_CAPTION);
        lblStatus.setForeground(UITheme.TEXT_MUTED);
        statusBar.add(lblStatus, BorderLayout.WEST);

        JLabel lblTime = new JLabel(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        lblTime.setFont(UITheme.FONT_CAPTION);
        lblTime.setForeground(UITheme.TEXT_MUTED);
        statusBar.add(lblTime, BorderLayout.EAST);

        // Update time every second
        Timer timer = new Timer(1000, e -> {
            lblTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
        });
        timer.start();

        return statusBar;
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            userManager.logout();
            UIUtils.fadeOut(this, 200, () -> {
                SwingUtilities.invokeLater(() -> {
                    new LoginFrame().setVisible(true);
                    MainFrame.this.dispose();
                });
            });
        }
    }

    private void setupKeyboardShortcuts() {
        // Ctrl+Q to quit
        getRootPane().registerKeyboardAction(e -> {
            handleLogout();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_Q, InputEvent.CTRL_DOWN_MASK), 
           JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Escape to close dialogs
        getRootPane().registerKeyboardAction(e -> {
            // Handle escape if needed
        }, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), 
           JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    protected void setStatus(String message) {
        lblStatus.setText(message);
    }

    // =========================================================================
    // DASHBOARD PANEL
    // =========================================================================
    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 0));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Top section: welcome + cards stacked vertically
        JPanel pnlTop = new JPanel();
        pnlTop.setOpaque(false);
        pnlTop.setLayout(new BoxLayout(pnlTop, BoxLayout.Y_AXIS));

        // Welcome section
        JLabel lblWelcome = new JLabel("Welcome back, " + currentUser.getFullName() + "!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblWelcome.setForeground(UITheme.TEXT_PRIMARY);
        lblWelcome.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblWelcome.setBorder(new EmptyBorder(0, 0, 20, 0));
        pnlTop.add(lblWelcome);

        // Metrics cards - fixed height
        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 20, 0));
        pnlCards.setOpaque(false);
        pnlCards.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlCards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));
        pnlCards.setPreferredSize(new Dimension(Integer.MAX_VALUE, 140));

        int totalResources = resourceStore.getAll().size();
        long pendingBookings = bookingStore.getAll().stream()
                .filter(b -> b.getApprovalStatus() == Booking.ApprovalStatus.PENDING)
                .count();
        long activeBookings = bookingStore.getAll().stream()
                .filter(b -> b.getApprovalStatus() == Booking.ApprovalStatus.APPROVED)
                .count();

        cardTotalResources = new DashboardCard("Total Resources", 
                String.valueOf(totalResources), UIUtils.Icons.RESOURCE, new Color(56, 189, 248));
        cardPendingBookings = new DashboardCard("Pending Approvals", 
                String.valueOf(pendingBookings), UIUtils.Icons.CLOCK, new Color(251, 191, 36));
        cardActiveBookings = new DashboardCard("Active Bookings", 
                String.valueOf(activeBookings), UIUtils.Icons.CHECK, new Color(52, 211, 153));

        pnlCards.add(cardTotalResources);
        pnlCards.add(cardPendingBookings);
        pnlCards.add(cardActiveBookings);

        pnlTop.add(pnlCards);

        panel.add(pnlTop, BorderLayout.NORTH);

        // Fill remaining space with empty panel
        JPanel pnlContent = new JPanel(new BorderLayout());
        pnlContent.setOpaque(false);
        panel.add(pnlContent, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================================
    // RESOURCE LISTING PANEL
    // =========================================================================
    private JPanel createResourceListingPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Filters
        JPanel pnlFilters = createFilterPanel();
        panel.add(pnlFilters, BorderLayout.NORTH);

        // Table
        String[] columns = {"Resource ID", "Type", "Location", "Capacity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblResources = new ModernTable(model);
        loadResourcesData();

        JScrollPane scrollPane = new JScrollPane(tblResources);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Actions
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActions.setOpaque(false);

        JButton btnBook = UIUtils.createButton("Book Selected", UITheme.PRIMARY);
        btnBook.setEnabled(false);
        btnBook.addActionListener(e -> openBookingDialog());
        pnlActions.add(btnBook);
        panel.add(pnlActions, BorderLayout.SOUTH);

        // Selection listener
        tblResources.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblResources.getSelectedRow();
                if (row >= 0) {
                    String status = tblResources.getValueAt(row, 4).toString();
                    btnBook.setEnabled(!status.equalsIgnoreCase("INACTIVE"));
                }
            }
        });

        return panel;
    }

    private JPanel createFilterPanel() {
        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        pnlFilters.setOpaque(false);

        JLabel lblType = new JLabel("Type:");
        lblType.setFont(UITheme.FONT_LABEL);
        lblType.setForeground(UITheme.TEXT_SECONDARY);
        pnlFilters.add(lblType);

        JComboBox<String> cbType = UIUtils.createComboBox(
                new String[]{"All", "Study Room", "Lecture Hall", "Computer Lab", "Projector Kit"});
        pnlFilters.add(cbType);

        JLabel lblLocation = new JLabel("Location:");
        lblLocation.setFont(UITheme.FONT_LABEL);
        lblLocation.setForeground(UITheme.TEXT_SECONDARY);
        pnlFilters.add(lblLocation);

        JComboBox<String> cbLocation = UIUtils.createComboBox(
                new String[]{"All", "Library", "Academic Block A", "IT Building", "AV Equipment Store"});
        pnlFilters.add(cbLocation);

        // Filter action
        ActionListener filterAction = e -> {
            loadResourcesData((String) cbType.getSelectedItem(), (String) cbLocation.getSelectedItem());
        };
        cbType.addActionListener(filterAction);
        cbLocation.addActionListener(filterAction);

        return pnlFilters;
    }

    private void loadResourcesData() {
        loadResourcesData("All", "All");
    }

    private void loadResourcesData(String typeFilter, String locationFilter) {
        DefaultTableModel model = (DefaultTableModel) tblResources.getModel();
        model.setRowCount(0);

        for (Resource r : resourceStore.getAll()) {
            boolean matchType = typeFilter.equals("All") || r.getType().equalsIgnoreCase(typeFilter);
            boolean matchLoc = locationFilter.equals("All") || r.getLocation().toLowerCase().contains(locationFilter.toLowerCase());
            
            if (matchType && matchLoc) {
                model.addRow(new Object[]{
                    r.getResourceId(),
                    r.getType(),
                    r.getLocation(),
                    r.getCapacity(),
                    r.getStatus().name()
                });
            }
        }
    }

    // =========================================================================
    // BOOKING DIALOG
    // =========================================================================
    private void openBookingDialog() {
        int selectedRow = tblResources.getSelectedRow();
        if (selectedRow < 0) return;

        String resId = tblResources.getValueAt(selectedRow, 0).toString();
        Resource resource = resourceStore.findById(resId);
        if (resource == null) return;

        JDialog dialog = new JDialog(this, "Book Resource", true);
        dialog.setSize(500, 450);
        dialog.setLocationRelativeTo(this);
        dialog.setUndecorated(true);
        
        // Make the dialog rounded (only if supported)
        try {
            dialog.setShape(new RoundRectangle2D.Double(0, 0, 500, 450, 16, 16));
        } catch (Exception e) {
            // Rounded windows not supported, continue with rectangular
        }

        JPanel pnlMain = new JPanel(new BorderLayout(0, 0));
        pnlMain.setBackground(UITheme.BG_CARD);
        dialog.setContentPane(pnlMain);

        // Header
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UITheme.PRIMARY);
        pnlHeader.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel lblTitle = new JLabel(UIUtils.Icons.BOOKING + " Book: " + resource.getType());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(UITheme.TEXT_PRIMARY);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        JButton btnClose = new JButton(UIUtils.Icons.X);
        btnClose.setFont(UITheme.FONT_BUTTON);
        btnClose.setForeground(UITheme.TEXT_PRIMARY);
        btnClose.setBackground(new Color(0, 0, 0, 0));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.addActionListener(e -> dialog.dispose());
        pnlHeader.add(btnClose, BorderLayout.EAST);

        pnlMain.add(pnlHeader, BorderLayout.NORTH);

        // Form
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(UITheme.BG_CARD);
        pnlForm.setBorder(new EmptyBorder(24, 24, 24, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;

        // Preview panel
        JPanel pnlPreview = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(UITheme.BG_ELEVATED);
                g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 8, 8));
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        pnlPreview.setOpaque(false);
        pnlPreview.setPreferredSize(new Dimension(400, 40));
        pnlPreview.setLayout(new GridBagLayout());
        
        JLabel lblPreview = new JLabel("Enter date & time to check availability");
        lblPreview.setFont(UITheme.FONT_LABEL);
        lblPreview.setForeground(UITheme.TEXT_SECONDARY);
        pnlPreview.add(lblPreview);
        
        pnlForm.add(pnlPreview, gbc);

        // Form fields
        gbc.gridwidth = 1;
        
        String[] timeSlots = {
            "08:00", "09:00", "10:00", "11:00", "12:00", "13:00", 
            "14:00", "15:00", "16:00", "17:00", "18:00", "19:00", "20:00"
        };
        
        JTextField txtStartDate = createFormField(pnlForm, gbc, "Start Date (BS):", "5 Shrawan 2083");
        JComboBox<String> cbStartTime = createComboField(pnlForm, gbc, "Start Time:", timeSlots, "10:00");
        JTextField txtEndDate = createFormField(pnlForm, gbc, "End Date (BS):", "5 Shrawan 2083");
        JComboBox<String> cbEndTime = createComboField(pnlForm, gbc, "End Time:", timeSlots, "12:00");

        JCheckBox chkOverride = new JCheckBox("Admin Override");
        chkOverride.setFont(UITheme.FONT_LABEL);
        chkOverride.setForeground(UITheme.TEXT_SECONDARY);
        chkOverride.setOpaque(false);
        chkOverride.setEnabled(currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING));
        gbc.gridx = 0;
        gbc.gridy += 10;
        gbc.gridwidth = 2;
        pnlForm.add(chkOverride, gbc);

        pnlMain.add(pnlForm, BorderLayout.CENTER);

        // Buttons
        JPanel pnlButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        pnlButtons.setBackground(UITheme.BG_CARD);

        JButton btnCancel = UIUtils.createOutlineButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());
        pnlButtons.add(btnCancel);

        JButton btnSubmit = UIUtils.createButton("Submit Booking", UITheme.PRIMARY);
        pnlButtons.add(btnSubmit);

        pnlMain.add(pnlButtons, BorderLayout.SOUTH);

        // Preview update logic
        Runnable updatePreview = () -> {
            try {
                BikramSambatDate bsStart = BikramSambatDate.parse(txtStartDate.getText());
                BikramSambatDate bsEnd = BikramSambatDate.parse(txtEndDate.getText());
                LocalDateTime start = LocalDateTime.of(bsStart.toGregorian(), LocalTime.parse((String) cbStartTime.getSelectedItem()));
                LocalDateTime end = LocalDateTime.of(bsEnd.toGregorian(), LocalTime.parse((String) cbEndTime.getSelectedItem()));

                if (end.isBefore(start) || end.isEqual(start)) {
                    lblPreview.setText("End time must be after start time");
                    lblPreview.setForeground(UITheme.ERROR);
                    return;
                }

                boolean hasConflict = false;
                Booking temp = new Booking("temp", resource.getResourceId(), currentUser.getUserId(), start, end);
                for (Booking b : bookingStore.getAll()) {
                    if (b.getResourceId().equals(resource.getResourceId()) && 
                        b.getApprovalStatus() == Booking.ApprovalStatus.APPROVED && 
                        temp.overlapsWith(b)) {
                        hasConflict = true;
                        break;
                    }
                }

                if (hasConflict && !chkOverride.isSelected()) {
                    lblPreview.setText("Conflicts with existing booking");
                    lblPreview.setForeground(UITheme.ERROR);
                } else {
                    lblPreview.setText(hasConflict ? "Conflict (Override Active)" : "Available");
                    lblPreview.setForeground(hasConflict ? UITheme.WARNING : UITheme.SUCCESS);
                }
            } catch (Exception ex) {
                lblPreview.setText("Invalid date/time format");
                lblPreview.setForeground(UITheme.TEXT_MUTED);
            }
        };

        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview.run(); }
            public void removeUpdate(DocumentEvent e) { updatePreview.run(); }
            public void changedUpdate(DocumentEvent e) { updatePreview.run(); }
        };
        txtStartDate.getDocument().addDocumentListener(dl);
        cbStartTime.addActionListener(e -> updatePreview.run());
        txtEndDate.getDocument().addDocumentListener(dl);
        cbEndTime.addActionListener(e -> updatePreview.run());
        chkOverride.addActionListener(e -> updatePreview.run());

        // Submit action
        btnSubmit.addActionListener(e -> {
            try {
                BikramSambatDate bsStart = BikramSambatDate.parse(txtStartDate.getText());
                BikramSambatDate bsEnd = BikramSambatDate.parse(txtEndDate.getText());
                LocalDateTime start = LocalDateTime.of(bsStart.toGregorian(), LocalTime.parse((String) cbStartTime.getSelectedItem()));
                LocalDateTime end = LocalDateTime.of(bsEnd.toGregorian(), LocalTime.parse((String) cbEndTime.getSelectedItem()));

                bookingManager.createBooking(resource.getResourceId(), currentUser.getUserId(), 
                        start, end, currentUser, chkOverride.isSelected());
                
                ToastNotification.show(getLayeredPane(), "Booking submitted successfully!", ToastNotification.Type.SUCCESS);
                dialog.dispose();
                refreshAllData();
            } catch (Exception ex) {
                ToastNotification.show(getLayeredPane(), ex.getMessage(), ToastNotification.Type.ERROR);
            }
        });

        updatePreview.run();
        dialog.setVisible(true);
    }

    private JTextField createFormField(JPanel panel, GridBagConstraints gbc, String label, String defaultValue) {
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        JTextField field = UIUtils.createTextField(defaultValue);
        field.setPreferredSize(new Dimension(200, UITheme.INPUT_HEIGHT));
        panel.add(field, gbc);

        return field;
    }

    private JComboBox<String> createComboField(JPanel panel, GridBagConstraints gbc, String label, String[] items, String defaultValue) {
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        JComboBox<String> combo = UIUtils.createComboBox(items);
        combo.setSelectedItem(defaultValue);
        combo.setPreferredSize(new Dimension(200, UITheme.INPUT_HEIGHT));
        panel.add(combo, gbc);

        return combo;
    }

    // =========================================================================
    // MY BOOKINGS PANEL
    // =========================================================================
    private JPanel createMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel lblTitle = UIUtils.createSectionTitle("My Bookings");
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Resource", "Start", "End", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblMyBookings = new ModernTable(model);
        loadMyBookingsData();

        JScrollPane scrollPane = new JScrollPane(tblMyBookings);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActions.setOpaque(false);

        JButton btnCancel = UIUtils.createButton("Cancel Booking", UITheme.ERROR);
        btnCancel.setEnabled(false);
        btnCancel.addActionListener(e -> cancelSelectedBooking());
        pnlActions.add(btnCancel);
        panel.add(pnlActions, BorderLayout.SOUTH);

        tblMyBookings.getSelectionModel().addListSelectionListener(e -> {
            int row = tblMyBookings.getSelectedRow();
            if (row >= 0) {
                String status = tblMyBookings.getValueAt(row, 4).toString();
                btnCancel.setEnabled(status.equals("PENDING") || status.equals("APPROVED"));
            }
        });

        return panel;
    }

    private void loadMyBookingsData() {
        DefaultTableModel model = (DefaultTableModel) tblMyBookings.getModel();
        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Booking b : bookingStore.getAll()) {
            if (b.getUserId().equals(currentUser.getUserId())) {
                Resource r = resourceStore.findById(b.getResourceId());
                model.addRow(new Object[]{
                    b.getBookingId(),
                    r != null ? r.getType() : b.getResourceId(),
                    b.getStartTime().format(dtf),
                    b.getEndTime().format(dtf),
                    b.getApprovalStatus().name()
                });
            }
        }
    }

    private void cancelSelectedBooking() {
        int row = tblMyBookings.getSelectedRow();
        if (row < 0) return;

        String bookingId = tblMyBookings.getValueAt(row, 0).toString();
        try {
            bookingManager.cancelBooking(bookingId, currentUser);
            ToastNotification.show(getLayeredPane(), "Booking cancelled", ToastNotification.Type.SUCCESS);
            loadMyBookingsData();
        } catch (UnauthorizedAccessException ex) {
            ToastNotification.show(getLayeredPane(), ex.getMessage(), ToastNotification.Type.ERROR);
        }
    }

    // =========================================================================
    // MANAGE BOOKINGS PANEL (ADMIN)
    // =========================================================================
    private JPanel createManageBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JLabel lblTitle = UIUtils.createSectionTitle("All Bookings");
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Resource", "User", "Start", "End", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllBookings = new ModernTable(model);
        loadAllBookingsData();

        JScrollPane scrollPane = new JScrollPane(tblAllBookings);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        pnlActions.setOpaque(false);

        JButton btnApprove = UIUtils.createButton("Approve", UITheme.SUCCESS);
        btnApprove.setEnabled(false);
        btnApprove.addActionListener(e -> approveSelectedBooking());
        pnlActions.add(btnApprove);

        JButton btnReject = UIUtils.createButton("Reject", UITheme.ERROR);
        btnReject.setEnabled(false);
        btnReject.addActionListener(e -> rejectSelectedBooking());
        pnlActions.add(btnReject);

        panel.add(pnlActions, BorderLayout.SOUTH);

        tblAllBookings.getSelectionModel().addListSelectionListener(e -> {
            int row = tblAllBookings.getSelectedRow();
            if (row >= 0) {
                String status = tblAllBookings.getValueAt(row, 5).toString();
                boolean isPending = status.equals("PENDING");
                btnApprove.setEnabled(isPending);
                btnReject.setEnabled(isPending);
            }
        });

        return panel;
    }

    private void loadAllBookingsData() {
        DefaultTableModel model = (DefaultTableModel) tblAllBookings.getModel();
        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Booking b : bookingStore.getAll()) {
            Resource r = resourceStore.findById(b.getResourceId());
            model.addRow(new Object[]{
                b.getBookingId(),
                r != null ? r.getType() : b.getResourceId(),
                b.getUserId(),
                b.getStartTime().format(dtf),
                b.getEndTime().format(dtf),
                b.getApprovalStatus().name()
            });
        }
    }

    private void approveSelectedBooking() {
        int row = tblAllBookings.getSelectedRow();
        if (row < 0) return;

        String bookingId = tblAllBookings.getValueAt(row, 0).toString();
        try {
            bookingManager.approveBooking(bookingId, currentUser);
            ToastNotification.show(getLayeredPane(), "Booking approved", ToastNotification.Type.SUCCESS);
            refreshAllData();
        } catch (UnauthorizedAccessException ex) {
            ToastNotification.show(getLayeredPane(), ex.getMessage(), ToastNotification.Type.ERROR);
        }
    }

    private void rejectSelectedBooking() {
        int row = tblAllBookings.getSelectedRow();
        if (row < 0) return;

        String bookingId = tblAllBookings.getValueAt(row, 0).toString();
        try {
            bookingManager.rejectBooking(bookingId, currentUser);
            ToastNotification.show(getLayeredPane(), "Booking rejected", ToastNotification.Type.WARNING);
            refreshAllData();
        } catch (UnauthorizedAccessException ex) {
            ToastNotification.show(getLayeredPane(), ex.getMessage(), ToastNotification.Type.ERROR);
        }
    }

    // =========================================================================
    // MANAGE RESOURCES PANEL (ADMIN)
    // =========================================================================
    private JPanel createManageResourcesPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Left side - Add form
        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setBackground(UITheme.BG_CARD);
        pnlForm.setBorder(new EmptyBorder(20, 20, 20, 20));
        pnlForm.setPreferredSize(new Dimension(280, 400));

        JLabel lblTitle = UIUtils.createSectionTitle("Add Resource");
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlForm.add(lblTitle);
        pnlForm.add(Box.createVerticalStrut(16));

        JTextField txtId = UIUtils.createTextField("R105");
        txtId.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Resource ID:", txtId);

        JComboBox<String> cbType = UIUtils.createComboBox(
                new String[]{"Study Room", "Lab Equipment", "Event Space"});
        cbType.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Type:", cbType);

        JTextField txtLoc = UIUtils.createTextField("Location");
        txtLoc.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Location:", txtLoc);

        JSpinner spinCap = new JSpinner(new SpinnerNumberModel(10, 1, 500, 1));
        spinCap.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Capacity:", spinCap);

        pnlForm.add(Box.createVerticalStrut(16));
        JButton btnAdd = UIUtils.createButton("Add Resource", UITheme.PRIMARY);
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        btnAdd.addActionListener(e -> addResource(txtId, cbType, txtLoc, spinCap));
        pnlForm.add(btnAdd);

        panel.add(pnlForm, BorderLayout.WEST);

        // Right side - Table
        String[] columns = {"ID", "Type", "Location", "Capacity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllResources = new ModernTable(model);
        loadAllResourcesData();

        JScrollPane scrollPane = new JScrollPane(tblAllResources);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Actions
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActions.setOpaque(false);

        JButton btnToggle = UIUtils.createButton("Toggle Status", UITheme.SECONDARY);
        btnToggle.setEnabled(false);
        btnToggle.addActionListener(e -> toggleResourceStatus());
        pnlActions.add(btnToggle);
        panel.add(pnlActions, BorderLayout.SOUTH);

        tblAllResources.getSelectionModel().addListSelectionListener(e -> {
            btnToggle.setEnabled(tblAllResources.getSelectedRow() >= 0);
        });

        return panel;
    }

    private void addFormField(JPanel panel, String label, JComponent field) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_LABEL);
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lbl);
        panel.add(Box.createVerticalStrut(6));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void loadAllResourcesData() {
        DefaultTableModel model = (DefaultTableModel) tblAllResources.getModel();
        model.setRowCount(0);

        for (Resource r : resourceStore.getAll()) {
            model.addRow(new Object[]{
                r.getResourceId(),
                r.getType(),
                r.getLocation(),
                r.getCapacity(),
                r.getStatus().name()
            });
        }
    }

    private void addResource(JTextField txtId, JComboBox<String> cbType, JTextField txtLoc, JSpinner spinCap) {
        String id = txtId.getText().trim();
        String type = cbType.getSelectedItem().toString();
        String loc = txtLoc.getText().trim();
        int cap = (Integer) spinCap.getValue();

        if (id.isEmpty() || loc.isEmpty()) {
            ToastNotification.show(getLayeredPane(), "Fill all fields", ToastNotification.Type.WARNING);
            return;
        }

        if (resourceStore.findById(id) != null) {
            ToastNotification.show(getLayeredPane(), "ID already exists", ToastNotification.Type.ERROR);
            return;
        }

        Resource r;
        if (type.equals("Study Room")) {
            r = new StudyRoom(id, loc, cap, Resource.Status.AVAILABLE);
        } else if (type.equals("Lab Equipment")) {
            r = new LabEquipment(id, loc, cap, Resource.Status.AVAILABLE);
        } else {
            r = new EventSpace(id, loc, cap, Resource.Status.AVAILABLE);
        }
        resourceStore.add(r);
        AppContext.getInstance().getFileManager().saveResources(resourceStore.getAll());
        
        ToastNotification.show(getLayeredPane(), "Resource added", ToastNotification.Type.SUCCESS);
        loadAllResourcesData();
        txtId.setText("");
        txtLoc.setText("");
    }

    private void toggleResourceStatus() {
        int row = tblAllResources.getSelectedRow();
        if (row < 0) return;

        String rId = tblAllResources.getValueAt(row, 0).toString();
        Resource r = resourceStore.findById(rId);
        if (r == null) return;

        r.setStatus(r.getStatus() == Resource.Status.INACTIVE ? 
            Resource.Status.AVAILABLE : Resource.Status.INACTIVE);
        
        AppContext.getInstance().getFileManager().saveResources(resourceStore.getAll());
        ToastNotification.show(getLayeredPane(), "Status updated", ToastNotification.Type.SUCCESS);
        loadAllResourcesData();
    }

    // =========================================================================
    // MANAGE USERS PANEL (ADMIN)
    // =========================================================================
    private JPanel createManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        // Form
        JPanel pnlForm = new JPanel();
        pnlForm.setLayout(new BoxLayout(pnlForm, BoxLayout.Y_AXIS));
        pnlForm.setBackground(UITheme.BG_CARD);
        pnlForm.setBorder(new EmptyBorder(20, 20, 20, 20));
        pnlForm.setPreferredSize(new Dimension(300, 400));

        JLabel lblTitle = UIUtils.createSectionTitle("Add User");
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlForm.add(lblTitle);
        pnlForm.add(Box.createVerticalStrut(16));

        JTextField txtUserId = UIUtils.createTextField("U004");
        txtUserId.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "User ID:", txtUserId);

        JTextField txtUsername = UIUtils.createTextField("username");
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Username:", txtUsername);

        JTextField txtName = UIUtils.createTextField("Full Name");
        txtName.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Full Name:", txtName);

        JPasswordField txtPass = UIUtils.createPasswordField("Password");
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Password:", txtPass);

        JComboBox<String> cbRole = UIUtils.createComboBox(new String[]{"Student", "Staff", "Admin"});
        cbRole.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Role:", cbRole);

        JTextField txtExtra = UIUtils.createTextField("Student No / Dept / Level");
        txtExtra.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        addFormField(pnlForm, "Detail:", txtExtra);

        pnlForm.add(Box.createVerticalStrut(16));
        JButton btnAdd = UIUtils.createButton("Create User", UITheme.PRIMARY);
        btnAdd.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnAdd.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        btnAdd.addActionListener(e -> addUser(txtUserId, txtUsername, txtName, txtPass, cbRole, txtExtra));
        pnlForm.add(btnAdd);

        panel.add(pnlForm, BorderLayout.WEST);

        // Table
        String[] columns = {"ID", "Username", "Name", "Role", "Detail"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllUsers = new ModernTable(model);
        loadAllUsersData();

        JScrollPane scrollPane = new JScrollPane(tblAllUsers);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void addUser(JTextField txtUserId, JTextField txtUsername, JTextField txtName, 
                        JPasswordField txtPass, JComboBox<String> cbRole, JTextField txtExtra) {
        String uId = txtUserId.getText().trim();
        String username = txtUsername.getText().trim();
        String name = txtName.getText().trim();
        String password = new String(txtPass.getPassword());
        String role = cbRole.getSelectedItem().toString();
        String extra = txtExtra.getText().trim();

        if (uId.isEmpty() || username.isEmpty() || name.isEmpty() || password.isEmpty() || extra.isEmpty()) {
            ToastNotification.show(getLayeredPane(), "Fill all fields", ToastNotification.Type.WARNING);
            return;
        }

        FileManager fm = AppContext.getInstance().getFileManager();
        List<User> users = fm.loadUsers();

        for (User u : users) {
            if (u.getUserId().equalsIgnoreCase(uId) || u.getUsername().equalsIgnoreCase(username)) {
                ToastNotification.show(getLayeredPane(), "User already exists", ToastNotification.Type.ERROR);
                return;
            }
        }

        User u;
        if (role.equals("Student")) {
            u = new Student(uId, username, User.hash(password), name, extra);
        } else if (role.equals("Staff")) {
            u = new Staff(uId, username, User.hash(password), name, extra);
        } else {
            u = new Admin(uId, username, User.hash(password), name, extra);
        }

        users.add(u);
        fm.saveUsers(users);
        
        ToastNotification.show(getLayeredPane(), "User created", ToastNotification.Type.SUCCESS);
        loadAllUsersData();
        
        txtUserId.setText("");
        txtUsername.setText("");
        txtName.setText("");
        txtPass.setText("");
        txtExtra.setText("");
    }

    private void loadAllUsersData() {
        DefaultTableModel model = (DefaultTableModel) tblAllUsers.getModel();
        model.setRowCount(0);

        List<User> users = AppContext.getInstance().getFileManager().loadUsers();
        for (User u : users) {
            String detail = "";
            if (u instanceof Student) {
                detail = ((Student) u).getStudentNumber();
            } else if (u instanceof Staff) {
                detail = ((Staff) u).getDepartment();
            } else if (u instanceof Admin) {
                detail = ((Admin) u).getAdminLevel();
            }

            model.addRow(new Object[]{
                u.getUserId(),
                u.getUsername(),
                u.getFullName(),
                u.getRoleLabel(),
                detail
            });
        }
    }

    // =========================================================================
    // SYSTEM LOGS PANEL (ADMIN)
    // =========================================================================
    private JPanel createSystemLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlHeader.setOpaque(false);

        JLabel lblTitle = UIUtils.createSectionTitle("System Logs");
        pnlHeader.add(lblTitle);

        JTextField txtFilter = UIUtils.createTextField("YYYY-MM-DD");
        txtFilter.setPreferredSize(new Dimension(120, UITheme.INPUT_HEIGHT));
        pnlHeader.add(txtFilter);

        JButton btnFilter = UIUtils.createButton("Filter", UITheme.PRIMARY);
        pnlHeader.add(btnFilter);

        JButton btnRefresh = UIUtils.createOutlineButton("Refresh");
        pnlHeader.add(btnRefresh);

        panel.add(pnlHeader, BorderLayout.NORTH);

        txtAreaLogs = new JTextArea();
        txtAreaLogs.setFont(UITheme.FONT_CODE);
        txtAreaLogs.setForeground(UITheme.TEXT_SECONDARY);
        txtAreaLogs.setBackground(UITheme.BG_CARD);
        txtAreaLogs.setEditable(false);
        txtAreaLogs.setBorder(new EmptyBorder(12, 16, 12, 16));

        JScrollPane scrollPane = new JScrollPane(txtAreaLogs);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        Runnable loadLogs = () -> {
            try {
                String logPath = "data/system_logs.txt";
                if (Files.exists(Paths.get(logPath))) {
                    String filter = txtFilter.getText().trim();
                    StringBuilder sb = new StringBuilder();
                    
                    for (String line : Files.readAllLines(Paths.get(logPath))) {
                        if (filter.isEmpty() || line.startsWith(filter)) {
                            sb.append(line).append("\n");
                        }
                    }
                    txtAreaLogs.setText(sb.toString());
                }
            } catch (IOException ex) {
                txtAreaLogs.setText("Error loading logs: " + ex.getMessage());
            }
        };

        btnFilter.addActionListener(e -> loadLogs.run());
        btnRefresh.addActionListener(e -> {
            txtFilter.setText("");
            loadLogs.run();
        });

        loadLogs.run();
        return panel;
    }

    // =========================================================================
    // REPORTS PANEL (ADMIN)
    // =========================================================================
    private JPanel createReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setBackground(UITheme.BG_PRIMARY);
        panel.setBorder(new EmptyBorder(24, 24, 24, 24));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        pnlHeader.setOpaque(false);

        JLabel lblTitle = UIUtils.createSectionTitle("System Reports");
        pnlHeader.add(lblTitle);

        JButton btnGenerate = UIUtils.createButton("Generate Report", UITheme.PRIMARY);
        pnlHeader.add(btnGenerate);

        panel.add(pnlHeader, BorderLayout.NORTH);

        JTextArea txtReport = new JTextArea();
        txtReport.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        txtReport.setForeground(UITheme.TEXT_PRIMARY);
        txtReport.setBackground(UITheme.BG_CARD);
        txtReport.setEditable(false);
        txtReport.setBorder(new EmptyBorder(16, 16, 16, 16));

        JScrollPane scrollPane = new JScrollPane(txtReport);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        panel.add(scrollPane, BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> {
            com.campus.booking.manager.ReportGenerator rg = new com.campus.booking.manager.ReportGenerator(bookingStore, resourceStore);
            txtReport.setText(rg.generateFullReport());
            txtReport.setCaretPosition(0);
        });

        return panel;
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    private void refreshAllData() {
        loadResourcesData();
        if (tblMyBookings != null) loadMyBookingsData();
        if (tblAllBookings != null) loadAllBookingsData();
        if (tblAllResources != null) loadAllResourcesData();
        if (tblAllUsers != null) loadAllUsersData();
    }
}
