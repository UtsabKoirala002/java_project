package com.campus.booking.gui.components;

import com.campus.booking.gui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern styled JTable with custom rendering
 */
public class ModernTable extends JTable {

    private static final Color ROW_BG = UITheme.BG_CARD;
    private static final Color ROW_ALT_BG = UITheme.BG_ELEVATED;
    private static final Color SELECTION_BG = new Color(0x4F, 0x46, 0xE5, 60);
    private static final Color SELECTION_FG = UITheme.TEXT_PRIMARY;

    public ModernTable() {
        super();
        setupTable();
    }

    public ModernTable(javax.swing.table.TableModel model) {
        super(model);
        setupTable();
    }

    private void setupTable() {
        setFont(UITheme.FONT_TABLE_CELL);
        setRowHeight(UITheme.TABLE_ROW_HEIGHT);
        setForeground(UITheme.TEXT_PRIMARY);
        setBackground(UITheme.BG_CARD);
        setSelectionBackground(SELECTION_BG);
        setSelectionForeground(SELECTION_FG);
        setGridColor(UITheme.DIVIDER);
        setShowHorizontalLines(true);
        setShowVerticalLines(false);
        setIntercellSpacing(new Dimension(0, 1));
        setBorder(new EmptyBorder(0, 0, 0, 0));
        setOpaque(false);
        
        // Custom header
        JTableHeader header = getTableHeader();
        header.setFont(UITheme.FONT_TABLE_HEADER);
        header.setForeground(UITheme.TEXT_SECONDARY);
        header.setBackground(UITheme.BG_SECONDARY);
        header.setBorder(new EmptyBorder(8, 16, 8, 16));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 44));
        header.setReorderingAllowed(false);
        header.setResizingAllowed(true);
    }

    @Override
    public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
        Component c = super.prepareRenderer(renderer, row, column);
        
        if (c instanceof JLabel) {
            JLabel label = (JLabel) c;
            label.setBorder(new EmptyBorder(0, 16, 0, 16));
            
            if (!isRowSelected(row)) {
                if (row % 2 == 0) {
                    label.setBackground(ROW_BG);
                } else {
                    label.setBackground(ROW_ALT_BG);
                }
            }
        }
        
        return c;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background
        g2d.setColor(UITheme.BG_CARD);
        g2d.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 12, 12));
        
        g2d.dispose();
        super.paintComponent(g);
    }
}
