package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.exception.InvalidBookingDurationException;
import com.campus.booking.exception.ResourceUnavailableException;
import com.campus.booking.exception.UnauthorizedAccessException;
import com.campus.booking.manager.BookingManager;
import com.campus.booking.manager.ResourceManager;
import com.campus.booking.manager.UserManager;
import com.campus.booking.model.Admin;
import com.campus.booking.model.Booking;
import com.campus.booking.model.Resource;
import com.campus.booking.model.Staff;
import com.campus.booking.model.Student;
import com.campus.booking.model.User;
import com.campus.booking.model.Permissions;
import com.campus.booking.util.BikramSambatDate;
import com.campus.booking.persistence.FileManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Main application window. Dynamically loads tabs based on the authenticated user's role.
 * Includes Resource Listing, Booking Dialog with Availability Preview, Admin Dashboard,
 * User Management, Resource Management, and System Log Viewer.
 * Owned by Dev5 & Dev3.
 */
public class MainFrame extends JFrame {

    private final User currentUser;
    private final UserManager userManager;
    private final BookingManager bookingManager;
    private final ResourceManager<Resource> resourceStore;
    private final ResourceManager<Booking> bookingStore;
    private final ResourceManager<User> userStore;

    private JTabbedPane tabbedPane;

    // View components to refresh
    private JTable tblResources;
    private JTable tblMyBookings;
    private JTable tblAllBookings;
    private JTable tblAllResources;
    private JTable tblAllUsers;
    private JTextArea txtAreaLogs;

    public MainFrame(User currentUser) {
        this.currentUser = currentUser;
        this.userManager = AppContext.getInstance().getUserManager();
        this.bookingManager = AppContext.getInstance().getBookingManager();
        this.resourceStore = AppContext.getInstance().getResourceStore();
        this.bookingStore = AppContext.getInstance().getBookingStore();
        this.userStore = AppContext.getInstance().getUserManager().login("admin", "admin123") ? null : null; // Hack to seed if needed, AppContext handles it.
        
        setTitle("Campus Booking System - " + currentUser.getFullName() + " (" + currentUser.getRoleLabel() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        // Styling the layout
        JPanel mainPane = new JPanel(new BorderLayout());
        mainPane.setBackground(UITheme.BACKGROUND);
        setContentPane(mainPane);

        // Header Panel
        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(UITheme.NAVY);
        pnlHeader.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        JLabel lblTitle = new JLabel("Campus Resource Booking System");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.WEST);

        JPanel pnlUserSection = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlUserSection.setOpaque(false);
        JLabel lblUser = new JLabel("Logged in: " + currentUser.getFullName() + " (" + currentUser.getRoleLabel() + ")");
        lblUser.setFont(UITheme.FONT_BODY);
        lblUser.setForeground(Color.WHITE);
        pnlUserSection.add(lblUser);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFont(UITheme.FONT_BUTTON);
        btnLogout.setBackground(UITheme.STATUS_RED);
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFocusPainted(false);
        btnLogout.addActionListener(e -> handleLogout());
        pnlUserSection.add(btnLogout);

        pnlHeader.add(pnlUserSection, BorderLayout.EAST);
        mainPane.add(pnlHeader, BorderLayout.NORTH);

        // Tabs initialization
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_SECTION);
        tabbedPane.setBackground(UITheme.CARD_WHITE);

        // Add Resource Listing tab (for all roles)
        tabbedPane.addTab("Browse & Book", createResourceListingPanel());

        if (currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING)) {
            // ADMIN TABS
            tabbedPane.addTab("Manage Bookings", createManageBookingsPanel());
            tabbedPane.addTab("Manage Resources", createManageResourcesPanel());
            tabbedPane.addTab("Manage Users", createManageUsersPanel());
            tabbedPane.addTab("System Logs", createSystemLogsPanel());
        } else {
            // STUDENT & STAFF TABS
            tabbedPane.addTab("My Bookings", createMyBookingsPanel());
        }

        mainPane.add(tabbedPane, BorderLayout.CENTER);
    }

    private void handleLogout() {
        userManager.logout();
        new LoginFrame().setVisible(true);
        this.dispose();
    }

    // =========================================================================
    // 1. RESOURCE LISTING PANEL (FOR ALL USERS)
    // =========================================================================
    private JPanel createResourceListingPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Filters panel at top
        JPanel pnlFilters = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlFilters.setBackground(UITheme.CARD_WHITE);
        pnlFilters.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1));

        JLabel lblType = new JLabel("Type:");
        lblType.setFont(UITheme.FONT_LABEL);
        pnlFilters.add(lblType);

        JComboBox<String> cbType = new JComboBox<>(new String[]{"All", "Study Room", "Lecture Hall", "Computer Lab", "Projector Kit"});
        cbType.setFont(UITheme.FONT_BODY);
        pnlFilters.add(cbType);

        JLabel lblLocation = new JLabel("Location:");
        lblLocation.setFont(UITheme.FONT_LABEL);
        pnlFilters.add(lblLocation);

        JComboBox<String> cbLocation = new JComboBox<>(new String[]{"All", "Library", "Academic Block A", "IT Building", "AV Equipment Store"});
        cbLocation.setFont(UITheme.FONT_BODY);
        pnlFilters.add(cbLocation);

        panel.add(pnlFilters, BorderLayout.NORTH);

        // Resources Table
        String[] columns = {"Resource ID", "Type", "Location", "Capacity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblResources = new JTable(model);
        tblResources.setFont(UITheme.FONT_BODY);
        tblResources.setRowHeight(25);
        tblResources.getTableHeader().setFont(UITheme.FONT_LABEL);
        JScrollPane scrollPane = new JScrollPane(tblResources);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Action Panel at bottom
        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActions.setBackground(UITheme.BACKGROUND);
        JButton btnBook = new JButton("Book Selected Resource");
        btnBook.setFont(UITheme.FONT_BUTTON);
        btnBook.setBackground(UITheme.ACCENT_BLUE);
        btnBook.setForeground(Color.WHITE);
        btnBook.setFocusPainted(false);
        btnBook.setEnabled(false);
        pnlActions.add(btnBook);
        panel.add(pnlActions, BorderLayout.SOUTH);

        // Load data helper
        Runnable loadTableData = () -> {
            model.setRowCount(0);
            String selType = (String) cbType.getSelectedItem();
            String selLoc = (String) cbLocation.getSelectedItem();

            for (Resource r : resourceStore.getAll()) {
                boolean matchType = selType.equals("All") || r.getType().equalsIgnoreCase(selType);
                boolean matchLoc = selLoc.equals("All") || r.getLocation().toLowerCase().contains(selLoc.toLowerCase());
                if (matchType && matchLoc) {
                    model.addRow(new Object[]{
                            r.getResourceId(),
                            r.getType(),
                            r.getLocation(),
                            r.getCapacity(),
                            r.getStatus()
                    });
                }
            }
        };

        // Listeners for selection & filters
        cbType.addActionListener(e -> loadTableData.run());
        cbLocation.addActionListener(e -> loadTableData.run());

        tblResources.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tblResources.getSelectedRow();
            if (selectedRow >= 0) {
                String statusStr = tblResources.getValueAt(selectedRow, 4).toString();
                if (statusStr.equalsIgnoreCase("INACTIVE")) {
                    btnBook.setEnabled(false);
                    btnBook.setBackground(UITheme.ACCENT_BLUE_DISABLED);
                    btnBook.setToolTipText("This resource has no available slots.");
                } else {
                    btnBook.setEnabled(true);
                    btnBook.setBackground(UITheme.ACCENT_BLUE);
                    btnBook.setToolTipText(null);
                }
            } else {
                btnBook.setEnabled(false);
                btnBook.setBackground(UITheme.ACCENT_BLUE_DISABLED);
                btnBook.setToolTipText(null);
            }
        });

        btnBook.addActionListener(e -> {
            int selectedRow = tblResources.getSelectedRow();
            if (selectedRow >= 0) {
                String resId = tblResources.getValueAt(selectedRow, 0).toString();
                Resource resource = resourceStore.findById(resId);
                if (resource != null) {
                    openBookingDialog(resource);
                }
            }
        });

        loadTableData.run();
        return panel;
    }

    // =========================================================================
    // 2. BOOKING DIALOG WITH AVAILABILITY PREVIEW
    // =========================================================================
    private void openBookingDialog(Resource resource) {
        JDialog dialog = new JDialog(this, "Request Booking - " + resource.getType(), true);
        dialog.setSize(480, 420);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        // Header Panel inside Dialog
        JPanel pnlDlgHeader = new JPanel(new GridLayout(2, 1, 5, 5));
        pnlDlgHeader.setBackground(UITheme.NAVY);
        pnlDlgHeader.setBorder(new EmptyBorder(10, 15, 10, 15));
        JLabel lblTitle = new JLabel("Book: " + resource.getType() + " (" + resource.getResourceId() + ")");
        lblTitle.setFont(UITheme.FONT_HEADER);
        lblTitle.setForeground(Color.WHITE);
        JLabel lblLoc = new JLabel("Location: " + resource.getLocation() + " | Capacity: " + resource.getCapacity());
        lblLoc.setFont(UITheme.FONT_BODY);
        lblLoc.setForeground(Color.WHITE);
        pnlDlgHeader.add(lblTitle);
        pnlDlgHeader.add(lblLoc);
        dialog.add(pnlDlgHeader, BorderLayout.NORTH);

        // Form Panel
        JPanel pnlForm = new JPanel(new GridBagLayout());
        pnlForm.setBackground(UITheme.BACKGROUND);
        pnlForm.setBorder(new EmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Preview Strip (Dynamic)
        JPanel pnlPreview = new JPanel(new BorderLayout());
        pnlPreview.setBackground(UITheme.UNKNOWN_BG);
        pnlPreview.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1));
        JLabel lblPreview = new JLabel("Enter date & time range to preview availability...", SwingConstants.CENTER);
        lblPreview.setFont(UITheme.FONT_BANNER);
        lblPreview.setForeground(UITheme.UNKNOWN_TEXT);
        pnlPreview.add(lblPreview, BorderLayout.CENTER);
        pnlPreview.setPreferredSize(new Dimension(420, 35));

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        pnlForm.add(pnlPreview, gbc);

        // Inputs
        gbc.gridwidth = 1;

        gbc.gridx = 0; gbc.gridy = 1;
        pnlForm.add(new JLabel("Start Date (BS):"), gbc);
        gbc.gridx = 1;
        JTextField txtStartDate = new JTextField("5 Shrawan 2083");
        txtStartDate.setFont(UITheme.FONT_BODY);
        pnlForm.add(txtStartDate, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        pnlForm.add(new JLabel("Start Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        JTextField txtStartTime = new JTextField("10:00");
        txtStartTime.setFont(UITheme.FONT_BODY);
        pnlForm.add(txtStartTime, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        pnlForm.add(new JLabel("End Date (BS):"), gbc);
        gbc.gridx = 1;
        JTextField txtEndDate = new JTextField("5 Shrawan 2083");
        txtEndDate.setFont(UITheme.FONT_BODY);
        pnlForm.add(txtEndDate, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        pnlForm.add(new JLabel("End Time (HH:MM):"), gbc);
        gbc.gridx = 1;
        JTextField txtEndTime = new JTextField("12:00");
        txtEndTime.setFont(UITheme.FONT_BODY);
        pnlForm.add(txtEndTime, gbc);

        // Admin Override check
        JCheckBox chkOverride = new JCheckBox("Override Rules (Admin Only)");
        chkOverride.setFont(UITheme.FONT_LABEL);
        chkOverride.setOpaque(false);
        chkOverride.setEnabled(currentUser.getPermissions().contains(Permissions.APPROVE_BOOKING));
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        pnlForm.add(chkOverride, gbc);

        dialog.add(pnlForm, BorderLayout.CENTER);

        // Buttons at bottom
        JPanel pnlDlgButtons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        pnlDlgButtons.setBackground(UITheme.BACKGROUND);
        JButton btnSubmit = new JButton("Request Booking");
        btnSubmit.setFont(UITheme.FONT_BUTTON);
        btnSubmit.setBackground(UITheme.ACCENT_BLUE);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setFocusPainted(false);
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setFont(UITheme.FONT_BUTTON);
        btnCancel.setBackground(UITheme.BORDER_GREY);
        btnCancel.setFocusPainted(false);
        pnlDlgButtons.add(btnCancel);
        pnlDlgButtons.add(btnSubmit);
        dialog.add(pnlDlgButtons, BorderLayout.SOUTH);

        // Dynamic preview handler
        Runnable updatePreview = () -> {
            try {
                BikramSambatDate bsStart = BikramSambatDate.parse(txtStartDate.getText());
                BikramSambatDate bsEnd = BikramSambatDate.parse(txtEndDate.getText());
                LocalDate dStart = bsStart.toGregorian();
                LocalDate dEnd = bsEnd.toGregorian();
                LocalTime tStart = LocalTime.parse(txtStartTime.getText());
                LocalTime tEnd = LocalTime.parse(txtEndTime.getText());

                LocalDateTime start = LocalDateTime.of(dStart, tStart);
                LocalDateTime end = LocalDateTime.of(dEnd, tEnd);

                if (end.isBefore(start) || end.isEqual(start)) {
                    lblPreview.setText("End time must be after start time");
                    pnlPreview.setBackground(UITheme.CONFLICT_BG);
                    lblPreview.setForeground(UITheme.CONFLICT_TEXT);
                    btnSubmit.setEnabled(false);
                    return;
                }

                long hours = java.time.Duration.between(start, end).toHours();
                if (hours > BookingManager.MAX_BOOKING_HOURS && !chkOverride.isSelected()) {
                    lblPreview.setText("Max booking duration is " + BookingManager.MAX_BOOKING_HOURS + " hours.");
                    pnlPreview.setBackground(UITheme.CONFLICT_BG);
                    lblPreview.setForeground(UITheme.CONFLICT_TEXT);
                    btnSubmit.setEnabled(false);
                    return;
                }

                // Check overlap in memory
                boolean overlap = false;
                Booking temp = new Booking("temp", resource.getResourceId(), currentUser.getUserId(), start, end);
                for (Booking b : bookingStore.getAll()) {
                    if (b.getResourceId().equals(resource.getResourceId()) && b.getApprovalStatus() == Booking.ApprovalStatus.APPROVED) {
                        if (temp.overlapsWith(b)) {
                            overlap = true;
                            break;
                        }
                    }
                }

                if (overlap) {
                    if (chkOverride.isSelected()) {
                        lblPreview.setText("Overlap detected! Admin override is active.");
                        pnlPreview.setBackground(UITheme.UNKNOWN_BG);
                        lblPreview.setForeground(UITheme.UNKNOWN_TEXT);
                        btnSubmit.setEnabled(true);
                    } else {
                        lblPreview.setText("This resource is already booked for part of this window");
                        pnlPreview.setBackground(UITheme.CONFLICT_BG);
                        lblPreview.setForeground(UITheme.CONFLICT_TEXT);
                        btnSubmit.setEnabled(false);
                    }
                } else {
                    lblPreview.setText("This resource is available");
                    pnlPreview.setBackground(UITheme.AVAILABLE_BG);
                    lblPreview.setForeground(UITheme.AVAILABLE_TEXT);
                    btnSubmit.setEnabled(true);
                }

            } catch (Exception ex) {
                lblPreview.setText("Malformed dates or times. Use format: 5 Shrawan 2083 & HH:MM");
                pnlPreview.setBackground(UITheme.UNKNOWN_BG);
                lblPreview.setForeground(UITheme.UNKNOWN_TEXT);
                btnSubmit.setEnabled(false);
            }
        };

        // Hook listeners
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updatePreview.run(); }
            public void removeUpdate(DocumentEvent e) { updatePreview.run(); }
            public void changedUpdate(DocumentEvent e) { updatePreview.run(); }
        };
        txtStartDate.getDocument().addDocumentListener(dl);
        txtStartTime.getDocument().addDocumentListener(dl);
        txtEndDate.getDocument().addDocumentListener(dl);
        txtEndTime.getDocument().addDocumentListener(dl);
        chkOverride.addActionListener(e -> updatePreview.run());

        // Cancel action
        btnCancel.addActionListener(e -> dialog.dispose());

        // Submit action
        btnSubmit.addActionListener(e -> {
            try {
                BikramSambatDate bsStart = BikramSambatDate.parse(txtStartDate.getText());
                BikramSambatDate bsEnd = BikramSambatDate.parse(txtEndDate.getText());
                LocalDateTime start = LocalDateTime.of(bsStart.toGregorian(), LocalTime.parse(txtStartTime.getText()));
                LocalDateTime end = LocalDateTime.of(bsEnd.toGregorian(), LocalTime.parse(txtEndTime.getText()));

                bookingManager.createBooking(resource.getResourceId(), currentUser.getUserId(), start, end, currentUser, chkOverride.isSelected());
                JOptionPane.showMessageDialog(dialog, "Booking request submitted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();

                // Refresh listings
                if (tblResources != null) refreshTable(tblResources);
                if (tblMyBookings != null) refreshMyBookingsData();
                if (tblAllBookings != null) refreshAllBookingsData();
                if (tblAllResources != null) refreshAllResourcesData();
            } catch (InvalidBookingDurationException | ResourceUnavailableException | UnauthorizedAccessException ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage(), "Booking Error", JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Formatting error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // Trigger initial check
        updatePreview.run();
        dialog.setVisible(true);
    }

    // =========================================================================
    // 3. STUDENT/STAFF - MY BOOKINGS PANEL
    // =========================================================================
    private JPanel createMyBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("My Booking Requests");
        lblTitle.setFont(UITheme.FONT_SECTION);
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Resource ID", "Start Time", "End Time", "Approval Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblMyBookings = new JTable(model);
        tblMyBookings.setFont(UITheme.FONT_BODY);
        tblMyBookings.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblMyBookings);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlActions.setBackground(UITheme.BACKGROUND);
        JButton btnCancel = new JButton("Cancel Selected Booking");
        btnCancel.setFont(UITheme.FONT_BUTTON);
        btnCancel.setBackground(UITheme.STATUS_RED);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setEnabled(false);
        pnlActions.add(btnCancel);
        panel.add(pnlActions, BorderLayout.SOUTH);

        tblMyBookings.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tblMyBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String status = tblMyBookings.getValueAt(selectedRow, 4).toString();
                btnCancel.setEnabled(status.equalsIgnoreCase("PENDING") || status.equalsIgnoreCase("APPROVED"));
            } else {
                btnCancel.setEnabled(false);
            }
        });

        btnCancel.addActionListener(e -> {
            int selectedRow = tblMyBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String bId = tblMyBookings.getValueAt(selectedRow, 0).toString();
                try {
                    bookingManager.cancelBooking(bId, currentUser);
                    JOptionPane.showMessageDialog(this, "Booking cancelled successfully.", "Cancelled", JOptionPane.INFORMATION_MESSAGE);
                    refreshMyBookingsData();
                    if (tblResources != null) refreshTable(tblResources);
                } catch (UnauthorizedAccessException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshMyBookingsData();
        return panel;
    }

    private void refreshMyBookingsData() {
        if (tblMyBookings == null) return;
        DefaultTableModel model = (DefaultTableModel) tblMyBookings.getModel();
        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Booking b : bookingStore.getAll()) {
            if (b.getUserId().equals(currentUser.getUserId())) {
                model.addRow(new Object[]{
                        b.getBookingId(),
                        b.getResourceId(),
                        b.getStartTime().format(dtf),
                        b.getEndTime().format(dtf),
                        b.getApprovalStatus()
                });
            }
        }
    }

    // =========================================================================
    // 4. ADMIN - MANAGE BOOKINGS PANEL
    // =========================================================================
    private JPanel createManageBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblTitle = new JLabel("All System Bookings & Approval Queue");
        lblTitle.setFont(UITheme.FONT_SECTION);
        panel.add(lblTitle, BorderLayout.NORTH);

        String[] columns = {"Booking ID", "Resource ID", "User ID", "Start Time", "End Time", "Status", "Conflict Warning"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllBookings = new JTable(model);
        tblAllBookings.setFont(UITheme.FONT_BODY);
        tblAllBookings.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblAllBookings);
        panel.add(scrollPane, BorderLayout.CENTER);

        JPanel pnlActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 5));
        pnlActions.setBackground(UITheme.BACKGROUND);
        
        JButton btnApprove = new JButton("Approve");
        btnApprove.setBackground(UITheme.ACCENT_BLUE);
        btnApprove.setForeground(Color.WHITE);
        btnApprove.setFont(UITheme.FONT_BUTTON);
        btnApprove.setEnabled(false);

        JButton btnReject = new JButton("Reject");
        btnReject.setBackground(UITheme.TEXT_GREY);
        btnReject.setForeground(Color.WHITE);
        btnReject.setFont(UITheme.FONT_BUTTON);
        btnReject.setEnabled(false);

        JButton btnCancel = new JButton("Cancel Booking");
        btnCancel.setBackground(UITheme.STATUS_RED);
        btnCancel.setForeground(Color.WHITE);
        btnCancel.setFont(UITheme.FONT_BUTTON);
        btnCancel.setEnabled(false);

        pnlActions.add(btnApprove);
        pnlActions.add(btnReject);
        pnlActions.add(btnCancel);
        panel.add(pnlActions, BorderLayout.SOUTH);

        tblAllBookings.getSelectionModel().addListSelectionListener(e -> {
            int selectedRow = tblAllBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String status = tblAllBookings.getValueAt(selectedRow, 5).toString();
                boolean isPending = status.equalsIgnoreCase("PENDING");
                boolean isActive = isPending || status.equalsIgnoreCase("APPROVED");
                btnApprove.setEnabled(isPending);
                btnReject.setEnabled(isPending);
                btnCancel.setEnabled(isActive);
            } else {
                btnApprove.setEnabled(false);
                btnReject.setEnabled(false);
                btnCancel.setEnabled(false);
            }
        });

        btnApprove.addActionListener(e -> {
            int selectedRow = tblAllBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String bId = tblAllBookings.getValueAt(selectedRow, 0).toString();
                try {
                    bookingManager.approveBooking(bId, currentUser);
                    refreshAllBookingsData();
                    if (tblResources != null) refreshTable(tblResources);
                } catch (UnauthorizedAccessException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnReject.addActionListener(e -> {
            int selectedRow = tblAllBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String bId = tblAllBookings.getValueAt(selectedRow, 0).toString();
                try {
                    bookingManager.rejectBooking(bId, currentUser);
                    refreshAllBookingsData();
                    if (tblResources != null) refreshTable(tblResources);
                } catch (UnauthorizedAccessException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        btnCancel.addActionListener(e -> {
            int selectedRow = tblAllBookings.getSelectedRow();
            if (selectedRow >= 0) {
                String bId = tblAllBookings.getValueAt(selectedRow, 0).toString();
                try {
                    bookingManager.cancelBooking(bId, currentUser);
                    refreshAllBookingsData();
                    if (tblResources != null) refreshTable(tblResources);
                } catch (UnauthorizedAccessException ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        refreshAllBookingsData();
        return panel;
    }

    private void refreshAllBookingsData() {
        if (tblAllBookings == null) return;
        DefaultTableModel model = (DefaultTableModel) tblAllBookings.getModel();
        model.setRowCount(0);
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        List<Booking> all = bookingStore.getAll();
        for (Booking b : all) {
            String conflictText = "None";
            if (b.getApprovalStatus() == Booking.ApprovalStatus.PENDING) {
                for (Booking other : all) {
                    if (other.getApprovalStatus() == Booking.ApprovalStatus.APPROVED 
                            && other.getResourceId().equals(b.getResourceId()) 
                            && b.overlapsWith(other)) {
                        conflictText = "⚠️ CONFLICTS with Approved ID: " + other.getBookingId();
                        break;
                    }
                }
            }

            model.addRow(new Object[]{
                    b.getBookingId(),
                    b.getResourceId(),
                    b.getUserId(),
                    b.getStartTime().format(dtf),
                    b.getEndTime().format(dtf),
                    b.getApprovalStatus(),
                    conflictText
            });
        }
    }

    // =========================================================================
    // 5. ADMIN - MANAGE RESOURCES PANEL
    // =========================================================================
    private JPanel createManageResourcesPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form left side, Table right side
        JPanel pnlLeft = new JPanel(new GridBagLayout());
        pnlLeft.setBackground(UITheme.CARD_WHITE);
        pnlLeft.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        pnlLeft.setPreferredSize(new Dimension(280, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel lblAdd = new JLabel("Add New Resource");
        lblAdd.setFont(UITheme.FONT_SECTION);
        pnlLeft.add(lblAdd, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Resource ID:"), gbc);
        gbc.gridy++;
        JTextField txtId = new JTextField();
        pnlLeft.add(txtId, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Type:"), gbc);
        gbc.gridy++;
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Study Room", "Lecture Hall", "Computer Lab", "Projector Kit"});
        pnlLeft.add(cbType, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Location:"), gbc);
        gbc.gridy++;
        JTextField txtLoc = new JTextField();
        pnlLeft.add(txtLoc, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Capacity:"), gbc);
        gbc.gridy++;
        JSpinner spinCap = new JSpinner(new SpinnerNumberModel(10, 1, 500, 1));
        pnlLeft.add(spinCap, gbc);

        gbc.gridy++;
        JButton btnAdd = new JButton("Create Resource");
        btnAdd.setBackground(UITheme.ACCENT_BLUE);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setFont(UITheme.FONT_BUTTON);
        pnlLeft.add(btnAdd, gbc);

        panel.add(pnlLeft, BorderLayout.WEST);

        // Table Panel
        JPanel pnlRight = new JPanel(new BorderLayout(10, 10));
        pnlRight.setBackground(UITheme.BACKGROUND);

        String[] columns = {"Resource ID", "Type", "Location", "Capacity", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllResources = new JTable(model);
        tblAllResources.setFont(UITheme.FONT_BODY);
        tblAllResources.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblAllResources);
        pnlRight.add(scrollPane, BorderLayout.CENTER);

        JButton btnToggle = new JButton("Toggle Availability (Offline/Online)");
        btnToggle.setFont(UITheme.FONT_BUTTON);
        btnToggle.setBackground(UITheme.ACCENT_BLUE);
        btnToggle.setForeground(Color.WHITE);
        btnToggle.setEnabled(false);
        pnlRight.add(btnToggle, BorderLayout.SOUTH);

        panel.add(pnlRight, BorderLayout.CENTER);

        // Toggle action
        tblAllResources.getSelectionModel().addListSelectionListener(e -> {
            btnToggle.setEnabled(tblAllResources.getSelectedRow() >= 0);
        });

        btnToggle.addActionListener(e -> {
            int selectedRow = tblAllResources.getSelectedRow();
            if (selectedRow >= 0) {
                String rId = tblAllResources.getValueAt(selectedRow, 0).toString();
                Resource resource = resourceStore.findById(rId);
                if (resource != null) {
                    if (resource.getStatus() == Resource.Status.INACTIVE) {
                        resource.setStatus(Resource.Status.AVAILABLE);
                        AppContext.getInstance().getFileManager().appendLog("RESOURCE_ONLINE | Admin " + currentUser.getUserId() + " put resource " + rId + " online.");
                    } else {
                        resource.setStatus(Resource.Status.INACTIVE);
                        AppContext.getInstance().getFileManager().appendLog("RESOURCE_OFFLINE | Admin " + currentUser.getUserId() + " took resource " + rId + " offline.");
                    }
                    AppContext.getInstance().getFileManager().saveResources(resourceStore.getAll());
                    refreshAllResourcesData();
                    if (tblResources != null) refreshTable(tblResources);
                }
            }
        });

        btnAdd.addActionListener(e -> {
            String rId = txtId.getText().trim();
            String type = cbType.getSelectedItem().toString();
            String loc = txtLoc.getText().trim();
            int cap = (Integer) spinCap.getValue();

            if (rId.isEmpty() || loc.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (resourceStore.findById(rId) != null) {
                JOptionPane.showMessageDialog(this, "Resource ID already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Resource res = new Resource(rId, type, loc, cap, Resource.Status.AVAILABLE);
            resourceStore.add(res);
            AppContext.getInstance().getFileManager().saveResources(resourceStore.getAll());
            AppContext.getInstance().getFileManager().appendLog("RESOURCE_CREATED | Admin " + currentUser.getUserId() + " created resource " + rId);

            txtId.setText("");
            txtLoc.setText("");
            refreshAllResourcesData();
            if (tblResources != null) refreshTable(tblResources);
        });

        refreshAllResourcesData();
        return panel;
    }

    private void refreshAllResourcesData() {
        if (tblAllResources == null) return;
        DefaultTableModel model = (DefaultTableModel) tblAllResources.getModel();
        model.setRowCount(0);
        for (Resource r : resourceStore.getAll()) {
            model.addRow(new Object[]{
                    r.getResourceId(),
                    r.getType(),
                    r.getLocation(),
                    r.getCapacity(),
                    r.getStatus()
            });
        }
    }

    // =========================================================================
    // 6. ADMIN - MANAGE USERS PANEL
    // =========================================================================
    private JPanel createManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Form Panel
        JPanel pnlLeft = new JPanel(new GridBagLayout());
        pnlLeft.setBackground(UITheme.CARD_WHITE);
        pnlLeft.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1),
                new EmptyBorder(15, 15, 15, 15)
        ));
        pnlLeft.setPreferredSize(new Dimension(300, 500));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.gridx = 0; gbc.gridy = 0;

        JLabel lblAdd = new JLabel("Add New User");
        lblAdd.setFont(UITheme.FONT_SECTION);
        pnlLeft.add(lblAdd, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("User ID (e.g. U004):"), gbc);
        gbc.gridy++;
        JTextField txtUserId = new JTextField();
        pnlLeft.add(txtUserId, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Username:"), gbc);
        gbc.gridy++;
        JTextField txtUser = new JTextField();
        pnlLeft.add(txtUser, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Full Name:"), gbc);
        gbc.gridy++;
        JTextField txtName = new JTextField();
        pnlLeft.add(txtName, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Password:"), gbc);
        gbc.gridy++;
        JPasswordField txtPass = new JPasswordField();
        pnlLeft.add(txtPass, gbc);

        gbc.gridy++;
        pnlLeft.add(new JLabel("Role:"), gbc);
        gbc.gridy++;
        JComboBox<String> cbRole = new JComboBox<>(new String[]{"Student", "Staff", "Admin"});
        pnlLeft.add(cbRole, gbc);

        gbc.gridy++;
        JLabel lblExtra = new JLabel("Student Number / Dept / Level:");
        pnlLeft.add(lblExtra, gbc);
        gbc.gridy++;
        JTextField txtExtra = new JTextField();
        pnlLeft.add(txtExtra, gbc);

        gbc.gridy++;
        JButton btnAddUser = new JButton("Create User Account");
        btnAddUser.setBackground(UITheme.ACCENT_BLUE);
        btnAddUser.setForeground(Color.WHITE);
        btnAddUser.setFont(UITheme.FONT_BUTTON);
        pnlLeft.add(btnAddUser, gbc);

        panel.add(pnlLeft, BorderLayout.WEST);

        // Table panel
        JPanel pnlRight = new JPanel(new BorderLayout(10, 10));
        pnlRight.setBackground(UITheme.BACKGROUND);

        String[] columns = {"User ID", "Username", "Full Name", "Role", "Detail Info"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tblAllUsers = new JTable(model);
        tblAllUsers.setFont(UITheme.FONT_BODY);
        tblAllUsers.setRowHeight(25);
        JScrollPane scrollPane = new JScrollPane(tblAllUsers);
        pnlRight.add(scrollPane, BorderLayout.CENTER);

        panel.add(pnlRight, BorderLayout.CENTER);

        btnAddUser.addActionListener(e -> {
            String uId = txtUserId.getText().trim();
            String username = txtUser.getText().trim();
            String name = txtName.getText().trim();
            String password = new String(txtPass.getPassword());
            String role = cbRole.getSelectedItem().toString();
            String extra = txtExtra.getText().trim();

            if (uId.isEmpty() || username.isEmpty() || name.isEmpty() || password.isEmpty() || extra.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter all fields.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Save to registry
            FileManager fm = AppContext.getInstance().getFileManager();
            List<User> list = fm.loadUsers();
            
            // Check existence
            for (User u : list) {
                if (u.getUserId().equalsIgnoreCase(uId) || u.getUsername().equalsIgnoreCase(username)) {
                    JOptionPane.showMessageDialog(this, "User ID or Username already exists.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            User u;
            if (role.equalsIgnoreCase("Student")) {
                u = new Student(uId, username, User.hash(password), name, extra);
            } else if (role.equalsIgnoreCase("Staff")) {
                u = new Staff(uId, username, User.hash(password), name, extra);
            } else {
                u = new Admin(uId, username, User.hash(password), name, extra);
            }

            list.add(u);
            fm.saveUsers(list);
            
            // Log user creation
            fm.appendLog("USER_CREATED | Admin " + currentUser.getUserId() + " created user " + uId + " (" + role + ").");

            txtUserId.setText("");
            txtUser.setText("");
            txtName.setText("");
            txtPass.setText("");
            txtExtra.setText("");

            refreshAllUsersData();
        });

        refreshAllUsersData();
        return panel;
    }

    private void refreshAllUsersData() {
        if (tblAllUsers == null) return;
        DefaultTableModel model = (DefaultTableModel) tblAllUsers.getModel();
        model.setRowCount(0);
        
        List<User> users = AppContext.getInstance().getFileManager().loadUsers();
        for (User u : users) {
            String detail = "";
            if (u instanceof Student s) detail = s.getStudentNumber();
            else if (u instanceof Staff st) detail = st.getDepartment();
            else if (u instanceof Admin a) detail = a.getAdminLevel();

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
    // 7. ADMIN - SYSTEM LOGS PANEL
    // =========================================================================
    private JPanel createSystemLogsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BACKGROUND);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel pnlLogHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        pnlLogHeader.setBackground(UITheme.CARD_WHITE);
        pnlLogHeader.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_GREY, 1));

        JLabel lblStart = new JLabel("Start Filter Date (YYYY-MM-DD):");
        lblStart.setFont(UITheme.FONT_LABEL);
        pnlLogHeader.add(lblStart);
        JTextField txtFilterStart = new JTextField(10);
        pnlLogHeader.add(txtFilterStart);

        JButton btnFilter = new JButton("Filter Logs");
        btnFilter.setFont(UITheme.FONT_BUTTON);
        btnFilter.setBackground(UITheme.ACCENT_BLUE);
        btnFilter.setForeground(Color.WHITE);
        pnlLogHeader.add(btnFilter);

        JButton btnRefresh = new JButton("Reset / Refresh");
        btnRefresh.setFont(UITheme.FONT_BUTTON);
        btnRefresh.setBackground(UITheme.BORDER_GREY);
        pnlLogHeader.add(btnRefresh);

        panel.add(pnlLogHeader, BorderLayout.NORTH);

        txtAreaLogs = new JTextArea();
        txtAreaLogs.setFont(new Font("Courier New", Font.PLAIN, 12));
        txtAreaLogs.setEditable(false);
        JScrollPane scroll = new JScrollPane(txtAreaLogs);
        panel.add(scroll, BorderLayout.CENTER);

        Runnable loadLogs = () -> {
            try {
                String logPath = "data/activity.log";
                if (Files.exists(Paths.get(logPath))) {
                    List<String> lines = Files.readAllLines(Paths.get(logPath));
                    
                    String startFilter = txtFilterStart.getText().trim();
                    StringBuilder sb = new StringBuilder();

                    for (String line : lines) {
                        if (!startFilter.isEmpty()) {
                            // Only match logs starting with filter string
                            if (!line.startsWith(startFilter)) {
                                continue;
                            }
                        }
                        sb.append(line).append("\n");
                    }
                    txtAreaLogs.setText(sb.toString());
                } else {
                    txtAreaLogs.setText("No log file found at data/activity.log.");
                }
            } catch (IOException ex) {
                txtAreaLogs.setText("Failed to read log file: " + ex.getMessage());
            }
        };

        btnFilter.addActionListener(e -> loadLogs.run());
        btnRefresh.addActionListener(e -> {
            txtFilterStart.setText("");
            loadLogs.run();
        });

        loadLogs.run();
        return panel;
    }

    private void refreshTable(JTable table) {
        if (table == tblResources) {
            // Re-trigger listing query
            tblResources.getParent().revalidate();
            // Trigger load data from the listing method by reloading from store
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            for (Resource r : resourceStore.getAll()) {
                model.addRow(new Object[]{
                        r.getResourceId(),
                        r.getType(),
                        r.getLocation(),
                        r.getCapacity(),
                        r.getStatus()
                });
            }
        }
    }
}
