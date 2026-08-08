package com.app.ui.theme;

import java.awt.Color;
import java.awt.Font;
import javax.swing.UIManager;

public class ThemeManager {

    private static boolean darkTheme = true;

    // Dark Mode Palette
    public static final Color DARK_BG = new Color(18, 24, 38);
    public static final Color DARK_PANEL_BG = new Color(28, 36, 56);
    public static final Color DARK_CARD_BG = new Color(38, 48, 74);
    public static final Color DARK_TEXT = new Color(240, 244, 248);
    public static final Color DARK_TEXT_MUTED = new Color(148, 163, 184);

    // Light Mode Palette
    public static final Color LIGHT_BG = new Color(245, 247, 250);
    public static final Color LIGHT_PANEL_BG = new Color(255, 255, 255);
    public static final Color LIGHT_CARD_BG = new Color(240, 243, 248);
    public static final Color LIGHT_TEXT = new Color(30, 41, 59);
    public static final Color LIGHT_TEXT_MUTED = new Color(100, 116, 139);

    // Brand Accents
    public static final Color PRIMARY = new Color(79, 70, 229);         // Indigo
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202);
    public static final Color ACCENT_SUCCESS = new Color(16, 185, 129);  // Emerald Green
    public static final Color ACCENT_WARNING = new Color(245, 158, 11);  // Amber
    public static final Color ACCENT_DANGER = new Color(239, 68, 68);    // Red
    public static final Color BORDER_COLOR = new Color(51, 65, 85);

    // Typography
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_MONO = new Font("Consolas", Font.PLAIN, 13);

    public static boolean isDarkTheme() { return darkTheme; }

    public static void setDarkTheme(boolean dark) {
        darkTheme = dark;
    }

    public static Color getBackgroundColor() { return darkTheme ? DARK_BG : LIGHT_BG; }
    public static Color getPanelBackground() { return darkTheme ? DARK_PANEL_BG : LIGHT_PANEL_BG; }
    public static Color getCardBackground() { return darkTheme ? DARK_CARD_BG : LIGHT_CARD_BG; }
    public static Color getTextColor() { return darkTheme ? DARK_TEXT : LIGHT_TEXT; }
    public static Color getTextMutedColor() { return darkTheme ? DARK_TEXT_MUTED : LIGHT_TEXT_MUTED; }

    public static void applySystemLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Default swing L&F fallback
        }
    }
}
