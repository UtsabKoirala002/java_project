package com.campus.booking.gui;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Modern Light Theme Design System for Campus Booking System
 * Professional UI with gradients, shadows, animations, and accessibility
 */
public final class UITheme {

    private UITheme() {}

    // =========================================================================
    // LIGHT THEME COLOR PALETTE
    // =========================================================================
    
    // Primary Colors
    public static final Color PRIMARY = new Color(79, 70, 229);        // Indigo 600
    public static final Color PRIMARY_DARK = new Color(55, 48, 163);   // Indigo 700
    public static final Color PRIMARY_LIGHT = new Color(129, 140, 248);  // Indigo 400
    
    // Secondary Colors  
    public static final Color SECONDARY = new Color(124, 58, 237);      // Violet 600
    public static final Color ACCENT = new Color(6, 182, 212);         // Cyan 500
    
    // Background Colors - DARK THEME
    public static final Color BG_PRIMARY = new Color(15, 23, 42);     // Slate 900
    public static final Color BG_SECONDARY = new Color(30, 41, 59);   // Slate 800
    public static final Color BG_CARD = new Color(30, 41, 59);        // Slate 800
    public static final Color BG_ELEVATED = new Color(51, 65, 85);    // Slate 700
    
    // Legacy compatibility
    public static final Color BACKGROUND = BG_PRIMARY;
    public static final Color CARD_WHITE = BG_CARD;
    public static final Color NAVY = PRIMARY_DARK;
    public static final Color ACCENT_BLUE = PRIMARY;
    public static final Color ACCENT_BLUE_DISABLED = new Color(147, 153, 179);
    
    // Text Colors - DARK THEME
    public static final Color TEXT_PRIMARY = new Color(248, 250, 252);   // Slate 50
    public static final Color TEXT_SECONDARY = new Color(148, 163, 184); // Slate 400
    public static final Color TEXT_MUTED = new Color(100, 116, 139);     // Slate 500
    public static final Color TEXT_GREY = TEXT_SECONDARY;
    
    // Border & Divider - DARK THEME
    public static final Color BORDER_LIGHT = new Color(51, 65, 85);      // Slate 700
    public static final Color BORDER_GREY = BORDER_LIGHT;
    public static final Color DIVIDER = new Color(51, 65, 85);           // Slate 700
    
    // Status Colors - Modern variants
    public static final Color SUCCESS = new Color(16, 185, 129);        // Emerald 500
    public static final Color SUCCESS_BG = new Color(209, 250, 229);     // Emerald 100
    
    public static final Color WARNING = new Color(245, 158, 11);        // Amber 500
    public static final Color WARNING_BG = new Color(254, 243, 199);     // Amber 100
    
    public static final Color ERROR = new Color(239, 68, 68);          // Red 500
    public static final Color ERROR_BG = new Color(254, 226, 226);      // Red 100
    public static final Color STATUS_RED = ERROR;
    
    public static final Color INFO = new Color(59, 130, 246);           // Blue 500
    public static final Color INFO_BG = new Color(191, 219, 254);        // Blue 100
    
    // Availability Colors
    public static final Color AVAILABLE_BG = SUCCESS_BG;
    public static final Color AVAILABLE_TEXT = SUCCESS;
    public static final Color CONFLICT_BG = ERROR_BG;
    public static final Color CONFLICT_TEXT = ERROR;
    public static final Color UNKNOWN_BG = WARNING_BG;
    public static final Color UNKNOWN_TEXT = WARNING;
    
    // Legacy
    public static final Color FIELD_READONLY_BG = BG_ELEVATED;

    // =========================================================================
    // TYPOGRAPHY
    // =========================================================================
    
    // Font families
    private static final String FONT_FAMILY = "Segoe UI";
    private static final String FONT_MONO = "JetBrains Mono";
    
    // Font sizes
    public static final int SIZE_XS = 11;
    public static final int SIZE_SM = 12;
    public static final int SIZE_BASE = 13;
    public static final int SIZE_LG = 14;
    public static final int SIZE_XL = 16;
    public static final int SIZE_2XL = 18;
    public static final int SIZE_3XL = 20;
    public static final int SIZE_4XL = 24;
    
    // Font styles - Legacy compatibility
    public static final Font FONT_HEADER = new Font(FONT_FAMILY, Font.BOLD, SIZE_3XL);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, SIZE_XL);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.PLAIN, SIZE_BASE);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, SIZE_BASE);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, SIZE_LG);
    public static final Font FONT_BANNER = new Font(FONT_FAMILY, Font.PLAIN, SIZE_LG);
    
    // Modern font styles
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, SIZE_4XL);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, SIZE_LG);
    public static final Font FONT_CAPTION = new Font(FONT_FAMILY, Font.PLAIN, SIZE_XS);
    public static final Font FONT_CODE = new Font(FONT_MONO, Font.PLAIN, SIZE_SM);
    public static final Font FONT_TABLE_HEADER = new Font(FONT_FAMILY, Font.BOLD, SIZE_SM);
    public static final Font FONT_TABLE_CELL = new Font(FONT_FAMILY, Font.PLAIN, SIZE_SM);

    // =========================================================================
    // SPACING & SIZING
    // =========================================================================
    
    public static final int SPACING_XS = 4;
    public static final int SPACING_SM = 8;
    public static final int SPACING_MD = 12;
    public static final int SPACING_LG = 16;
    public static final int SPACING_XL = 24;
    public static final int SPACING_2XL = 32;
    
    // Component sizes
    public static final int BUTTON_HEIGHT = 40;
    public static final int INPUT_HEIGHT = 38;
    public static final int TABLE_ROW_HEIGHT = 36;
    
    // Border radius
    public static final int RADIUS_SM = 6;
    public static final int RADIUS_MD = 8;
    public static final int RADIUS_LG = 12;
    public static final int RADIUS_XL = 16;
    public static final int RADIUS_FULL = 9999;

    // =========================================================================
    // SHADOWS (Simulated with borders)
    // =========================================================================
    
    public static final Color SHADOW_COLOR = new Color(0, 0, 0, 20);
    public static final Color SHADOW_COLOR_LG = new Color(0, 0, 0, 30);
    
    // =========================================================================
    // ANIMATION CONSTANTS
    // =========================================================================
    
    public static final int ANIMATION_DURATION_MS = 200;
    public static final int ANIMATION_FADE_STEP = 20;
    public static final int TOAST_DURATION_MS = 3000;

    // =========================================================================
    // BORDERS
    // =========================================================================
    
    public static Border createBorder(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }
    
    public static Border createPadding(int padding) {
        return BorderFactory.createEmptyBorder(padding, padding, padding, padding);
    }
    
    public static Border createPadding(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }

    // =========================================================================
    // HELPER METHODS
    // =========================================================================
    
    /**
     * Creates a rounded panel with the specified background color
     */
    public static JPanel createRoundedPanel(int radius, Color background) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(background);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        return panel;
    }
    
    /**
     * Creates a gradient paint from two colors
     */
    public static GradientPaint createGradient(Color c1, Color c2, int width, int height) {
        return new GradientPaint(0, 0, c1, width, height, c2);
    }
    
    /**
     * Lightens a color by the specified amount
     */
    public static Color lighten(Color color, float amount) {
        int r = Math.min(255, (int) (color.getRed() + (255 - color.getRed()) * amount));
        int g = Math.min(255, (int) (color.getGreen() + (255 - color.getGreen()) * amount));
        int b = Math.min(255, (int) (color.getBlue() + (255 - color.getBlue()) * amount));
        return new Color(r, g, b, color.getAlpha());
    }
    
    /**
     * Darkens a color by the specified amount
     */
    public static Color darken(Color color, float amount) {
        int r = Math.max(0, (int) (color.getRed() * (1 - amount)));
        int g = Math.max(0, (int) (color.getGreen() * (1 - amount)));
        int b = Math.max(0, (int) (color.getBlue() * (1 - amount)));
        return new Color(r, g, b, color.getAlpha());
    }
    
    /**
     * Sets alpha channel on a color
     */
    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
    }
}
