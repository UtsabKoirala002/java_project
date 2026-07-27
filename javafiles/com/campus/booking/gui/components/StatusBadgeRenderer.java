package com.campus.booking.gui.components;

import com.campus.booking.gui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Custom table cell renderer for status badges with rounded corners
 */
public class StatusBadgeRenderer extends DefaultTableCellRenderer {

    private static final Color PENDING_BG = new Color(0x59, 0x45, 0x06);
    private static final Color PENDING_FG = new Color(0xFB, 0xBF, 0x24);
    
    private static final Color APPROVED_BG = new Color(0x06, 0x4E, 0x3B);
    private static final Color APPROVED_FG = new Color(0x34, 0xD3, 0x99);
    
    private static final Color REJECTED_BG = new Color(0x7F, 0x1D, 0x1D);
    private static final Color REJECTED_FG = new Color(0xF8, 0x71, 0x71);
    
    private static final Color CANCELLED_BG = new Color(0x33, 0x41, 0x5E);
    private static final Color CANCELLED_FG = new Color(0x94, 0xA3, 0xB8);
    
    private static final Color AVAILABLE_BG = new Color(0x06, 0x4E, 0x3B);
    private static final Color AVAILABLE_FG = new Color(0x34, 0xD3, 99);
    
    private static final Color PARTIALLY_BOOKED_BG = new Color(0x59, 0x45, 0x06);
    private static final Color PARTIALLY_BOOKED_FG = new Color(0xFB, 0xBF, 0x24);
    
    private static final Color INACTIVE_BG = new Color(0x7F, 0x1D, 0x1D);
    private static final Color INACTIVE_FG = new Color(0xF8, 0x71, 0x71);

    public StatusBadgeRenderer() {
        setHorizontalAlignment(SwingConstants.CENTER);
        setFont(UITheme.FONT_CAPTION);
        setBorder(new EmptyBorder(4, 12, 4, 12));
        setOpaque(false);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                    boolean hasFocus, int row, int column) {
        setText(value != null ? value.toString() : "");
        
        String status = value != null ? value.toString().toUpperCase() : "";
        
        Color bg, fg;
        switch (status) {
            case "PENDING":
                bg = PENDING_BG;
                fg = PENDING_FG;
                break;
            case "APPROVED":
                bg = APPROVED_BG;
                fg = APPROVED_FG;
                break;
            case "REJECTED":
                bg = REJECTED_BG;
                fg = REJECTED_FG;
                break;
            case "CANCELLED":
                bg = CANCELLED_BG;
                fg = CANCELLED_FG;
                break;
            case "AVAILABLE":
                bg = AVAILABLE_BG;
                fg = AVAILABLE_FG;
                break;
            case "PARTIALLY_BOOKED":
                bg = PARTIALLY_BOOKED_BG;
                fg = PARTIALLY_BOOKED_FG;
                break;
            case "INACTIVE":
                bg = INACTIVE_BG;
                fg = INACTIVE_FG;
                break;
            default:
                bg = new Color(0x33, 0x41, 0x5E);
                fg = UITheme.TEXT_SECONDARY;
        }
        
        setBackground(bg);
        setForeground(fg);
        
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.setColor(getBackground());
        g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 6, 6));
        g2d.dispose();
        
        super.paintComponent(g);
    }
}
