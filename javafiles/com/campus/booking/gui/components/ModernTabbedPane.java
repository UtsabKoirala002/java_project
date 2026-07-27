package com.campus.booking.gui.components;

import com.campus.booking.gui.UITheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ModernTabbedPane extends JTabbedPane {

    public ModernTabbedPane() {
        setUI(new ModernTabUI());
        setFont(UITheme.FONT_LABEL);
        setBackground(UITheme.BG_SECONDARY);
        setOpaque(false);
        setBorder(new EmptyBorder(0, 16, 16, 16));
    }

    private static class ModernTabUI extends BasicTabbedPaneUI {
        private static final int TAB_HEIGHT = 44;
        private static final int TAB_PADDING = 20;

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabAreaInsets = new Insets(0, 0, 0, 0);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabInsets = new Insets(12, TAB_PADDING, 12, TAB_PADDING);
            contentBorderInsets = new Insets(16, 0, 0, 0);
        }

        @Override
        protected int calculateTabHeight(int tabPlacement, int tabIndex, int fontHeight) {
            return TAB_HEIGHT;
        }

        @Override
        protected void paintTab(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex, 
                               Rectangle iconRect, Rectangle textRect) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                 RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            Rectangle tabRect = rects[tabIndex];
            int selectedIndex = tabPane.getSelectedIndex();
            boolean isSelected = tabIndex == selectedIndex;

            if (isSelected) {
                g2d.setColor(UITheme.PRIMARY);
                g2d.fill(new RoundRectangle2D.Double(
                    tabRect.x, tabRect.y, 
                    tabRect.width - 1, tabRect.height,
                    10, 10
                ));
            } else {
                g2d.setColor(new Color(0, 0, 0, 0));
                if (getRolloverTab() == tabIndex) {
                    g2d.setColor(new Color(79, 70, 229, 40));
                    g2d.fill(new RoundRectangle2D.Double(
                        tabRect.x, tabRect.y,
                        tabRect.width - 1, tabRect.height,
                        10, 10
                    ));
                }
            }

            g2d.dispose();
            super.paintTab(g, tabPlacement, rects, tabIndex, iconRect, textRect);
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics,
                                int tabIndex, String title, Rectangle textRect, boolean isSelected) {
            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                                 RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2d.setFont(font);
            g2d.setColor(isSelected ? UITheme.TEXT_PRIMARY : UITheme.TEXT_SECONDARY);
            
            FontMetrics fm = g2d.getFontMetrics();
            int textWidth = fm.stringWidth(title);
            int x = textRect.x + (textRect.width - textWidth) / 2;
            int y = textRect.y + fm.getAscent() + (textRect.height - fm.getHeight()) / 2;
            
            g2d.drawString(title, x, y);
            g2d.dispose();
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, 
                                          int x, int y, int w, int h, boolean isSelected) {
            // Handled in paintTab
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, 
                                      int x, int y, int w, int h, boolean isSelected) {
            // Handled in paintTab
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, 
                                          int tabIndex, Rectangle iconRect, Rectangle textRect, 
                                          boolean isSelected) {
        }
    }
}
