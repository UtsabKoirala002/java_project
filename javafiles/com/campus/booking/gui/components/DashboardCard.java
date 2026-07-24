package com.campus.booking.gui.components;

import com.campus.booking.gui.UITheme;
import com.campus.booking.gui.UIUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class DashboardCard extends JPanel {

    private final JLabel lblValue;
    private final JLabel lblTitle;
    private final JLabel lblIcon;
    private final JLabel lblTrend;

    public DashboardCard(String title, String value, String icon, Color accentColor) {
        setOpaque(false);
        setLayout(new BorderLayout(12, 12));
        setBorder(new EmptyBorder(20, 20, 20, 20));
        setPreferredSize(new Dimension(200, 120));

        JPanel pnlIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40));
                g2d.fillOval(0, 0, 48, 48);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        pnlIcon.setOpaque(false);
        pnlIcon.setPreferredSize(new Dimension(48, 48));
        pnlIcon.setLayout(new GridBagLayout());
        
        lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblIcon.setForeground(accentColor);
        pnlIcon.add(lblIcon);

        add(pnlIcon, BorderLayout.WEST);

        JPanel pnlContent = new JPanel();
        pnlContent.setOpaque(false);
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));

        lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_CAPTION);
        lblTitle.setForeground(UITheme.TEXT_SECONDARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblTitle);

        lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblValue.setForeground(UITheme.TEXT_PRIMARY);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblValue);

        lblTrend = new JLabel(" ");
        lblTrend.setFont(UITheme.FONT_CAPTION);
        lblTrend.setForeground(UITheme.TEXT_MUTED);
        lblTrend.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblTrend);

        add(pnlContent, BorderLayout.CENTER);
    }

    public void setValue(String value) {
        lblValue.setText(value);
    }

    public void setTrend(String trend, boolean positive) {
        String arrow = positive ? "↑" : "↓";
        lblTrend.setText(arrow + " " + trend);
        lblTrend.setForeground(positive ? UITheme.SUCCESS : UITheme.ERROR);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 2, getHeight() - 2, 16, 16));
        g2d.setColor(UITheme.BG_CARD);
        g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 16, 16));
        g2d.setColor(UITheme.BORDER_LIGHT);
        g2d.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2.5, getHeight() - 2.5, 16, 16));
        g2d.dispose();
        super.paintComponent(g);
    }
}
