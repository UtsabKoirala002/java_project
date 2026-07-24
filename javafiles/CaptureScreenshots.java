package com.campus.booking.gui;

import com.campus.booking.AppContext;
import com.campus.booking.model.User;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.time.LocalDateTime;

/**
 * Utility to programmatically drive the application and take clean, high-resolution
 * screenshots of all UI frames (Login, Browse, Bookings, Resources, Users, Logs,
 * and Booking Dialog with availability banner).
 * Saves images directly to the Gemini artifact directory.
 */
public class CaptureScreenshots {

    private static final String ARTIFACT_DIR = "C:\\Users\\user\\.gemini\\antigravity\\brain\\47c2eebf-0a4a-41b1-ab61-24062d51db6f\\";

    public static void main(String[] args) throws Exception {
        System.out.println("Starting UI Screenshot Capture...");

        // Initialize AppContext
        AppContext.getInstance();

        // 1. Capture Login Frame (Clean State)
        final LoginFrame loginFrame = new LoginFrame();
        loginFrame.setVisible(true);
        Thread.sleep(1000);
        captureWindow(loginFrame, "login_screen.png");

        // 2. Perform Admin Login
        final JTextField txtUserAdmin = (JTextField) getPrivateField(loginFrame, "txtUsername");
        final JPasswordField txtPassAdmin = (JPasswordField) getPrivateField(loginFrame, "txtPassword");
        final JButton btnLoginAdmin = (JButton) getPrivateField(loginFrame, "btnLogin");

        txtUserAdmin.setText("admin");
        txtPassAdmin.setText("admin123");
        // Trigger login
        SwingUtilities.invokeAndWait(() -> btnLoginAdmin.doClick());
        Thread.sleep(1500);

        // Find the opened MainFrame
        MainFrame adminFrame = null;
        for (Window w : Window.getWindows()) {
            if (w instanceof MainFrame && w.isVisible()) {
                adminFrame = (MainFrame) w;
                break;
            }
        }

        if (adminFrame == null) {
            System.err.println("Error: Admin MainFrame not found!");
            System.exit(1);
        }

        // Capture Admin Dashboard - Tab 0: Browse & Book
        final MainFrame fAdmin = adminFrame;
        captureWindow(fAdmin, "admin_dashboard_browse.png");

        final JTabbedPane tabbedPaneAdmin = (JTabbedPane) getPrivateField(fAdmin, "tabbedPane");

        // Switch to Tab 1: Manage Bookings
        SwingUtilities.invokeAndWait(() -> tabbedPaneAdmin.setSelectedIndex(1));
        Thread.sleep(1000);
        captureWindow(fAdmin, "admin_dashboard_bookings.png");

        // Switch to Tab 2: Manage Resources
        SwingUtilities.invokeAndWait(() -> tabbedPaneAdmin.setSelectedIndex(2));
        Thread.sleep(1000);
        captureWindow(fAdmin, "admin_dashboard_resources.png");

        // Switch to Tab 3: Manage Users
        SwingUtilities.invokeAndWait(() -> tabbedPaneAdmin.setSelectedIndex(3));
        Thread.sleep(1000);
        captureWindow(fAdmin, "admin_dashboard_users.png");

        // Switch to Tab 4: System Logs
        SwingUtilities.invokeAndWait(() -> tabbedPaneAdmin.setSelectedIndex(4));
        Thread.sleep(1000);
        captureWindow(fAdmin, "admin_dashboard_logs.png");

        // Close Admin Frame
        SwingUtilities.invokeAndWait(() -> fAdmin.dispose());
        Thread.sleep(1000);

        // 3. Perform Student Login
        final LoginFrame studentLogin = new LoginFrame();
        studentLogin.setVisible(true);
        Thread.sleep(500);

        final JTextField txtUserStudent = (JTextField) getPrivateField(studentLogin, "txtUsername");
        final JPasswordField txtPassStudent = (JPasswordField) getPrivateField(studentLogin, "txtPassword");
        final JButton btnLoginStudent = (JButton) getPrivateField(studentLogin, "btnLogin");

        txtUserStudent.setText("student1");
        txtPassStudent.setText("student123");
        SwingUtilities.invokeAndWait(() -> btnLoginStudent.doClick());
        Thread.sleep(1500);

        MainFrame studentFrame = null;
        for (Window w : Window.getWindows()) {
            if (w instanceof MainFrame && w.isVisible()) {
                studentFrame = (MainFrame) w;
                break;
            }
        }

        if (studentFrame == null) {
            System.err.println("Error: Student MainFrame not found!");
            System.exit(1);
        }

        final MainFrame fStudent = studentFrame;

        // Capture Student Browse View
        captureWindow(fStudent, "student_dashboard_browse.png");

        // Open Booking Dialog
        final JTable tblResources = (JTable) getPrivateField(fStudent, "tblResources");
        SwingUtilities.invokeAndWait(() -> tblResources.setRowSelectionInterval(0, 0));
        Thread.sleep(500);

        // Find the Book button and click it
        final JButton btnBook = findButton(fStudent, "Book Selected Resource");
        if (btnBook != null) {
            SwingUtilities.invokeLater(() -> btnBook.doClick());
            Thread.sleep(1500);

            // Find the dialog
            JDialog bookingDialog = null;
            for (Window w : Window.getWindows()) {
                if (w instanceof JDialog && w.isVisible()) {
                    bookingDialog = (JDialog) w;
                    break;
                }
            }

            if (bookingDialog != null) {
                captureWindow(bookingDialog, "booking_dialog_preview.png");
                // Close the dialog
                final JDialog fDialog = bookingDialog;
                SwingUtilities.invokeAndWait(() -> fDialog.dispose());
            } else {
                System.err.println("Error: Booking Dialog not found!");
            }
        } else {
            System.err.println("Error: Book button not found!");
        }

        // Switch to Student Tab 1: My Bookings
        final JTabbedPane tabbedPaneStudent = (JTabbedPane) getPrivateField(fStudent, "tabbedPane");
        SwingUtilities.invokeAndWait(() -> tabbedPaneStudent.setSelectedIndex(1));
        Thread.sleep(1000);
        captureWindow(fStudent, "student_dashboard_mybookings.png");

        // Close Student Frame
        SwingUtilities.invokeAndWait(() -> fStudent.dispose());

        System.out.println("All screenshots captured successfully!");
        System.exit(0);
    }

    private static Object getPrivateField(Object obj, String fieldName) throws Exception {
        Class<?> clazz = obj.getClass();
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(obj);
            } catch (NoSuchFieldException e) {
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field " + fieldName + " not found in hierarchy.");
    }

    private static JButton findButton(Container container, String text) {
        for (Component c : container.getComponents()) {
            if (c instanceof JButton && ((JButton) c).getText().equalsIgnoreCase(text)) {
                return (JButton) c;
            } else if (c instanceof Container) {
                JButton b = findButton((Container) c, text);
                if (b != null) return b;
            }
        }
        return null;
    }

    private static void captureWindow(Window window, String filename) {
        // Enforce layout updates
        window.invalidate();
        window.validate();
        window.repaint();

        BufferedImage image = new BufferedImage(window.getWidth(), window.getHeight(), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        window.paint(g);
        g.dispose();

        File outputFile = new File(ARTIFACT_DIR + filename);
        try {
            ImageIO.write(image, "png", outputFile);
            System.out.println("Saved screenshot: " + outputFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Failed to write image " + filename + ": " + e.getMessage());
        }
    }
}
