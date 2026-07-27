package com.campus.booking.gui.components;

import com.campus.booking.gui.UITheme;
import com.campus.booking.gui.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Toast notification component for non-intrusive feedback
 */
public class ToastNotification extends JPanel {

    public enum Type {
        SUCCESS(UITheme.SUCCESS_BG, UITheme.SUCCESS, UIUtils.Icons.SUCCESS),
        ERROR(UITheme.ERROR_BG, UITheme.ERROR, UIUtils.Icons.ERROR),
        WARNING(UITheme.WARNING_BG, UITheme.WARNING, UIUtils.Icons.WARNING),
        INFO(UITheme.INFO_BG, UITheme.INFO, UIUtils.Icons.INFO);

        final Color background;
        final Color foreground;
        final String icon;

        Type(Color background, Color foreground, String icon) {
            this.background = background;
            this.foreground = foreground;
            this.icon = icon;
        }
    }

    private final JLabel lblIcon;
    private final JLabel lblMessage;
    private final Type type;

    public ToastNotification(String message, Type type) {
        this.type = type;
        setOpaque(false);
        setLayout(new BorderLayout(12, 0));
        setBorder(new EmptyBorder(14, 18, 14, 18));
        setPreferredSize(new Dimension(350, 50));

        lblIcon = new JLabel(type.icon);
        lblIcon.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblIcon.setForeground(type.foreground);
        add(lblIcon, BorderLayout.WEST);

        lblMessage = new JLabel(message);
        lblMessage.setFont(UITheme.FONT_BODY);
        lblMessage.setForeground(new Color(15, 23, 42)); // Dark Slate for readability on light backgrounds
        add(lblMessage, BorderLayout.CENTER);

        JButton btnClose = new JButton(UIUtils.Icons.X);
        btnClose.setFont(UITheme.FONT_CAPTION);
        btnClose.setForeground(UITheme.TEXT_MUTED);
        btnClose.setBackground(new Color(0, 0, 0, 0));
        btnClose.setBorderPainted(false);
        btnClose.setContentAreaFilled(false);
        btnClose.setFocusPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        add(btnClose, BorderLayout.EAST);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 2, getHeight() - 2, 12, 12));
        g2d.setColor(type.background);
        g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 12, 12));
        g2d.setColor(new Color(type.foreground.getRed(), type.foreground.getGreen(), type.foreground.getBlue(), 80));
        g2d.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2.5, getHeight() - 2.5, 12, 12));
        g2d.setColor(type.foreground);
        g2d.fill(new RoundRectangle2D.Double(0, 0, 4, getHeight() - 2, 2, 2));
        g2d.dispose();
        super.paintComponent(g);
    }

    public static void show(JLayeredPane layeredPane, String message, Type type) {
        if (layeredPane == null) return;

        ToastNotification toast = new ToastNotification(message, type);
        int x = (layeredPane.getWidth() - toast.getPreferredSize().width) / 2;
        int y = layeredPane.getHeight() - toast.getPreferredSize().height - 30;
        toast.setBounds(x, y, toast.getPreferredSize().width, toast.getPreferredSize().height);
        layeredPane.add(toast, JLayeredPane.POPUP_LAYER);

        Timer fadeOutTimer = new Timer(UITheme.TOAST_DURATION_MS, e -> {
            fadeOut(toast, layeredPane);
        });
        fadeOutTimer.setRepeats(false);
        fadeOutTimer.start();
    }

    private static void fadeOut(ToastNotification toast, JLayeredPane layeredPane) {
        final float[] opacity = {1.0f};
        Timer timer = new Timer(50, null);
        timer.addActionListener(e -> {
            opacity[0] -= 0.1f;
            if (opacity[0] <= 0) {
                layeredPane.remove(toast);
                layeredPane.repaint();
                timer.stop();
            } else {
                toast.setOpaque(false);
                toast.repaint();
            }
        });
        timer.start();
    }
}
