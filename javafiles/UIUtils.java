package com.campus.booking.gui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.*;

/**
 * Modern UI Utilities and Custom Components for Campus Booking System
 * Provides reusable, animated, and styled components
 */
public final class UIUtils {

    private UIUtils() {}

    // =========================================================================
    // MODERN BUTTON FACTORY
    // =========================================================================
    
    /**
     * Creates a modern styled button with hover effects
     */
    public static JButton createButton(String text, Color bgColor) {
        return createButton(text, bgColor, UITheme.TEXT_PRIMARY, null);
    }
    
    /**
     * Creates a modern styled button with hover effects and icon
     */
    public static JButton createButton(String text, Color bgColor, Color textColor, String iconText) {
        JButton button = new JButton(iconText != null ? iconText + " " + text : text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color bg = getModel().isPressed() ? UITheme.darken(bgColor, 0.1f) :
                           getModel().isRollover() ? UITheme.lighten(bgColor, 0.1f) : bgColor;
                
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(UITheme.FONT_BUTTON);
        button.setForeground(textColor != null ? textColor : UITheme.TEXT_PRIMARY);
        button.setBackground(bgColor);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(0, UITheme.SPACING_LG, 0, UITheme.SPACING_LG));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, UITheme.BUTTON_HEIGHT));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }
    
    /**
     * Creates a secondary/outline button
     */
    public static JButton createOutlineButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isRollover()) {
                    g2.setColor(UITheme.withAlpha(UITheme.PRIMARY, 40));
                    g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                            UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                }
                
                g2.setColor(UITheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setFont(UITheme.FONT_BUTTON);
        button.setForeground(UITheme.TEXT_SECONDARY);
        button.setOpaque(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setBorder(new EmptyBorder(0, UITheme.SPACING_LG, 0, UITheme.SPACING_LG));
        button.setPreferredSize(new Dimension(button.getPreferredSize().width, UITheme.BUTTON_HEIGHT));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.BUTTON_HEIGHT));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        return button;
    }

    // =========================================================================
    // MODERN INPUT FIELD
    // =========================================================================
    
    /**
     * Creates a modern styled text field with floating label effect
     */
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(UITheme.BG_PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                
                g2.setColor(hasFocus() ? UITheme.PRIMARY : UITheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2.dispose();
                
                super.paintComponent(g);
                
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2d.setColor(new Color(156, 163, 175));
                    g2d.setFont(getFont());
                    g2d.drawString(placeholder, getInsets().left + 12, getHeight() / 2 + 4);
                    g2d.dispose();
                }
            }
        };
        
        field.setFont(UITheme.FONT_BODY);
        field.setForeground(UITheme.TEXT_PRIMARY);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(0, 12, 0, 12));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, UITheme.INPUT_HEIGHT));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        field.setCaretColor(UITheme.PRIMARY);
        
        return field;
    }
    
    /**
     * Creates a modern styled password field
     */
    public static JPasswordField createPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(UITheme.BG_PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                
                g2.setColor(hasFocus() ? UITheme.PRIMARY : UITheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2.dispose();
                
                super.paintComponent(g);
                
                if (getPassword().length == 0 && !hasFocus()) {
                    Graphics2D g2d = (Graphics2D) g.create();
                    g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, 
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2d.setColor(new Color(156, 163, 175));
                    g2d.setFont(getFont());
                    g2d.drawString(placeholder, getInsets().left + 12, getHeight() / 2 + 4);
                    g2d.dispose();
                }
            }
        };
        
        field.setFont(UITheme.FONT_BODY);
        field.setForeground(UITheme.TEXT_PRIMARY);
        field.setOpaque(false);
        field.setBorder(new EmptyBorder(0, 12, 0, 12));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, UITheme.INPUT_HEIGHT));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        field.setCaretColor(UITheme.PRIMARY);
        
        return field;
    }

    // =========================================================================
    // MODERN COMBO BOX
    // =========================================================================
    
    /**
     * Creates a modern styled combo box
     */
    public static <E> JComboBox<E> createComboBox(E[] items) {
        JComboBox<E> combo = new JComboBox<>(items) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(UITheme.BG_PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                
                g2.setColor(hasFocus() ? UITheme.PRIMARY : UITheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 1.5, getHeight() - 1.5, 
                        UITheme.RADIUS_MD, UITheme.RADIUS_MD));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        combo.setFont(UITheme.FONT_BODY);
        combo.setForeground(UITheme.TEXT_PRIMARY);
        combo.setBackground(UITheme.BG_PRIMARY);
        combo.setOpaque(false);
        combo.setPreferredSize(new Dimension(combo.getPreferredSize().width, UITheme.INPUT_HEIGHT));
        combo.setMaximumSize(new Dimension(Integer.MAX_VALUE, UITheme.INPUT_HEIGHT));
        
        return combo;
    }

    // =========================================================================
    // MODERN CARD PANEL
    // =========================================================================
    
    /**
     * Creates a modern card panel with rounded corners and shadow effect
     */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(new Color(0, 0, 0, 8));
                g2.fill(new RoundRectangle2D.Double(2, 2, getWidth() - 2, getHeight() - 2, 
                        UITheme.RADIUS_LG, UITheme.RADIUS_LG));
                
                g2.setColor(UITheme.BG_CARD);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 2, getHeight() - 2, 
                        UITheme.RADIUS_LG, UITheme.RADIUS_LG));
                
                g2.setColor(UITheme.BORDER_LIGHT);
                g2.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2.5, getHeight() - 2.5, 
                        UITheme.RADIUS_LG, UITheme.RADIUS_LG));
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(UITheme.SPACING_LG, UITheme.SPACING_LG, 
                UITheme.SPACING_LG, UITheme.SPACING_LG));
        
        return card;
    }

    // =========================================================================
    // STATUS BADGE COMPONENT
    // =========================================================================
    
    /**
     * Creates a status badge label with rounded corners
     */
    public static JLabel createStatusBadge(String text, Color bgColor, Color textColor) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 
                        UITheme.RADIUS_SM, UITheme.RADIUS_SM));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        badge.setFont(UITheme.FONT_CAPTION);
        badge.setForeground(textColor);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));
        
        return badge;
    }

    // =========================================================================
    // SEPARATOR
    // =========================================================================
    
    /**
     * Creates a horizontal separator line
     */
    public static JSeparator createSeparator() {
        JSeparator sep = new JSeparator(JSeparator.HORIZONTAL);
        sep.setForeground(UITheme.BORDER_LIGHT);
        sep.setBackground(UITheme.BORDER_LIGHT);
        return sep;
    }

    // =========================================================================
    // ANIMATION UTILITIES
    // =========================================================================
    
    /**
     * Fades in a window smoothly
     */
    public static void fadeIn(Window window) {
        fadeIn(window, UITheme.ANIMATION_DURATION_MS);
    }
    
    /**
     * Fades in a window smoothly with specified duration
     */
    public static void fadeIn(Window window, int durationMs) {
        if (!isTranslucencySupported()) {
            window.setVisible(true);
            return;
        }
        
        window.setOpacity(0f);
        window.setVisible(true);
        
        final int steps = durationMs / UITheme.ANIMATION_FADE_STEP;
        final float stepSize = 1.0f / steps;
        
        Timer timer = new Timer(UITheme.ANIMATION_FADE_STEP, null);
        timer.addActionListener(new ActionListener() {
            private int currentStep = 0;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                currentStep++;
                float opacity = Math.min(1.0f, stepSize * currentStep);
                window.setOpacity(opacity);
                
                if (currentStep >= steps) {
                    timer.stop();
                    window.setOpacity(1.0f);
                }
            }
        });
        timer.start();
    }
    
    /**
     * Fades out a window smoothly
     */
    public static void fadeOut(Window window, Runnable onComplete) {
        fadeOut(window, UITheme.ANIMATION_DURATION_MS, onComplete);
    }
    
    /**
     * Fades out a window smoothly with specified duration
     */
    public static void fadeOut(Window window, int durationMs, Runnable onComplete) {
        if (!isTranslucencySupported()) {
            window.setVisible(false);
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }
        
        final int steps = durationMs / UITheme.ANIMATION_FADE_STEP;
        final float stepSize = 1.0f / steps;
        
        Timer timer = new Timer(UITheme.ANIMATION_FADE_STEP, null);
        timer.addActionListener(new ActionListener() {
            private int currentStep = 0;
            
            @Override
            public void actionPerformed(ActionEvent e) {
                currentStep++;
                float opacity = Math.max(0.0f, 1.0f - stepSize * currentStep);
                window.setOpacity(opacity);
                
                if (currentStep >= steps) {
                    timer.stop();
                    window.setOpacity(0.0f);
                    if (onComplete != null) {
                        onComplete.run();
                    }
                }
            }
        });
        timer.start();
    }

    // =========================================================================
    // GRADIENT PANEL
    // =========================================================================
    
    /**
     * Creates a panel with gradient background
     */
    public static JPanel createGradientPanel(Color start, Color end) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g.create();
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                GradientPaint gp = new GradientPaint(0, 0, start, getWidth(), getHeight(), end);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                g2d.dispose();
            }
        };
    }

    // =========================================================================
    // MODERN LABELS
    // =========================================================================
    
    /**
     * Creates a styled section title label
     */
    public static JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_SECTION);
        label.setForeground(UITheme.TEXT_PRIMARY);
        return label;
    }
    
    /**
     * Creates a styled body text label
     */
    public static JLabel createBodyLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_BODY);
        label.setForeground(new Color(75, 85, 99));
        return label;
    }
    
    /**
     * Creates a styled caption label
     */
    public static JLabel createCaptionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(UITheme.FONT_CAPTION);
        label.setForeground(new Color(156, 163, 175));
        return label;
    }

    // =========================================================================
    // ICON HELPER (Text-based icons for simplicity)
    // =========================================================================
    
    private static boolean isTranslucencySupported() {
        try {
            return GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().isWindowTranslucencySupported(
                        GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        } catch (Exception e) {
            return false;
        }
    }
    
    public static class Icons {
        public static final String USER = "👤";
        public static final String LOCK = "🔒";
        public static final String HOME = "🏠";
        public static final String CALENDAR = "📅";
        public static final String CLOCK = "🕐";
        public static final String CHECK = "✓";
        public static final String X = "✕";
        public static final String PLUS = "+";
        public static final String MINUS = "−";
        public static final String SEARCH = "🔍";
        public static final String SETTINGS = "⚙";
        public static final String BOOKING = "📋";
        public static final String RESOURCE = "🏢";
        public static final String LOGS = "📜";
        public static final String LOGOUT = "🚪";
        public static final String WARNING = "⚠";
        public static final String INFO = "ℹ";
        public static final String SUCCESS = "✓";
        public static final String ERROR = "✗";
        public static final String EDIT = "✎";
        public static final String DELETE = "🗑";
        public static final String FILTER = "⋔";
        public static final String REFRESH = "↻";
    }
}
