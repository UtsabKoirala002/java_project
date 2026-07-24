package com.campus.booking;

import com.campus.booking.gui.LoginFrame;

import javax.swing.*;

/** Application entry point — boots AppContext, then shows the Login form (Figure 3). */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            AppContext.getInstance(); // eager-load managers + seed/persisted data
            new LoginFrame().setVisible(true);
        });
    }
}
