package com.app;

import com.app.ui.MainFrame;
import com.app.ui.theme.ThemeManager;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Set Look and Feel
        ThemeManager.applySystemLookAndFeel();

        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.showLoginFlow();
        });
    }
}
