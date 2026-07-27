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
    private final Color accentColor;

    public DashboardCard(String title, String value, String icon, Color accentColor) {
        this.accentColor = accentColor;
        setOpaque(false);
        setLayout(new BorderLayout(16, 0));
        setBorder(new EmptyBorder(20, 24, 20, 24));

        // Left: accent strip + icon circle
        JPanel pnlLeft = new JPanel(new BorderLayout(0, 0));
        pnlLeft.setOpaque(false);
        pnlLeft.setPreferredSize(new Dimension(52, 52));
        pnlLeft.setMinimumSize(new Dimension(52, 52));

        // Icon circle - properly centered
        JPanel pnlIcon = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Filled circle with accent color at low alpha
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 50));
                int size = Math.min(getWidth(), getHeight());
                int x = (getWidth() - size) / 2;
                int y = (getHeight() - size) / 2;
                g2d.fillOval(x, y, size, size);
                // Inner ring
                g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 90));
                g2d.setStroke(new BasicStroke(2f));
                g2d.drawOval(x + 2, y + 2, size - 4, size - 4);
                g2d.dispose();
                super.paintComponent(g);
            }
        };
        pnlIcon.setOpaque(false);
        pnlIcon.setPreferredSize(new Dimension(52, 52));
        pnlIcon.setMinimumSize(new Dimension(52, 52));
        pnlIcon.setMaximumSize(new Dimension(52, 52));

        lblIcon = new JLabel(icon, SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        lblIcon.setForeground(accentColor);
        lblIcon.setHorizontalAlignment(SwingConstants.CENTER);
        lblIcon.setVerticalAlignment(SwingConstants.CENTER);
        pnlIcon.add(lblIcon);

        // Wrap icon in a vertically centered container
        JPanel pnlIconWrapper = new JPanel(new GridBagLayout());
        pnlIconWrapper.setOpaque(false);
        pnlIconWrapper.add(pnlIcon);
        
        add(pnlIconWrapper, BorderLayout.WEST);

        // Right: text content
        JPanel pnlContent = new JPanel();
        pnlContent.setOpaque(false);
        pnlContent.setLayout(new BoxLayout(pnlContent, BoxLayout.Y_AXIS));

        pnlContent.add(Box.createVerticalGlue());

        lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(UITheme.TEXT_SECONDARY);
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblTitle);

        pnlContent.add(Box.createVerticalStrut(4));

        lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 34));
        lblValue.setForeground(UITheme.TEXT_PRIMARY);
        lblValue.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblValue);

        lblTrend = new JLabel(" ");
        lblTrend.setFont(UITheme.FONT_CAPTION);
        lblTrend.setForeground(UITheme.TEXT_MUTED);
        lblTrend.setAlignmentX(Component.LEFT_ALIGNMENT);
        pnlContent.add(lblTrend);

        pnlContent.add(Box.createVerticalGlue());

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

        int w = getWidth();
        int h = getHeight();

        // Shadow
        g2d.setColor(new Color(0, 0, 0, 40));
        g2d.fill(new RoundRectangle2D.Double(3, 3, w - 3, h - 3, 16, 16));

        // Card background
        g2d.setColor(UITheme.BG_CARD);
        g2d.fill(new RoundRectangle2D.Double(0, 0, w - 3, h - 3, 16, 16));

        // Left accent strip (4px wide gradient bar)
        g2d.setClip(new RoundRectangle2D.Double(0, 0, w - 3, h - 3, 16, 16));
        GradientPaint gp = new GradientPaint(0, 0, accentColor, 0, h, 
                UITheme.darken(accentColor, 0.3f));
        g2d.setPaint(gp);
        g2d.fillRect(0, 0, 5, h);

        // Border
        g2d.setClip(null);
        g2d.setColor(new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 40));
        g2d.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 3.5, h - 3.5, 16, 16));

        g2d.dispose();
        super.paintComponent(g);
    }
}
