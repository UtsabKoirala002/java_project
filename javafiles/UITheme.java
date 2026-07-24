package com.campus.booking.gui;

import java.awt.*;

/**
 * Single source of truth for colours and fonts across every GUI form, so the
 * Login Form, Booking Form, Resource Listing and Admin Dashboard all render
 * as one consistent product rather than four separately-styled screens.
 */
public final class UITheme {

    private UITheme() {
    }

    // Core palette
    public static final Color BACKGROUND = new Color(0xEF, 0xED, 0xE8);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color NAVY = new Color(0x1B, 0x2A, 0x4A);
    public static final Color ACCENT_BLUE = new Color(0x2F, 0x73, 0xF2);
    public static final Color ACCENT_BLUE_DISABLED = new Color(0xA8, 0xC3, 0xEA);
    public static final Color TEXT_GREY = new Color(0x6E, 0x6E, 0x6E);
    public static final Color BORDER_GREY = new Color(0xD8, 0xD6, 0xD0);
    public static final Color FIELD_READONLY_BG = new Color(0xF5, 0xF4, 0xF0);
    public static final Color STATUS_RED = new Color(0xC0, 0x39, 0x2B);

    // Availability-banner palette — mirrors BookingManager.RadarStatus
    public static final Color CONFLICT_BG = new Color(0xF8, 0xD7, 0xD7);
    public static final Color CONFLICT_TEXT = new Color(0xB0, 0x3A, 0x3A);
    public static final Color UNKNOWN_BG = new Color(0xFB, 0xEA, 0xC0);
    public static final Color UNKNOWN_TEXT = new Color(0x9C, 0x7A, 0x22);
    public static final Color AVAILABLE_BG = new Color(0xD9, 0xF0, 0xDC);
    public static final Color AVAILABLE_TEXT = new Color(0x2E, 0x7D, 0x46);

    // Typography
    public static final Font FONT_HEADER = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_SECTION = new Font("SansSerif", Font.PLAIN, 16);
    public static final Font FONT_LABEL = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BODY = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font("SansSerif", Font.BOLD, 14);
    public static final Font FONT_BANNER = new Font("SansSerif", Font.PLAIN, 14);
}
