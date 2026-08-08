package com.app.ui.components;

import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CustomTextField extends JTextField {
    private String placeholder = "";
    private int cornerRadius = 8;

    public CustomTextField() {
        this("", "");
    }

    public CustomTextField(String placeholder) {
        this("", placeholder);
    }

    public CustomTextField(String text, String placeholder) {
        super(text);
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(ThemeManager.FONT_REGULAR);
        setForeground(ThemeManager.getTextColor());
        setCaretColor(ThemeManager.PRIMARY);
        setBorder(new EmptyBorder(8, 12, 8, 12));
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Background
        g2.setColor(ThemeManager.getCardBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));

        // Border
        if (hasFocus()) {
            g2.setColor(ThemeManager.PRIMARY);
            g2.setStroke(new BasicStroke(2.0f));
        } else {
            g2.setColor(ThemeManager.BORDER_COLOR);
            g2.setStroke(new BasicStroke(1.0f));
        }
        g2.draw(new RoundRectangle2D.Float(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius));

        g2.dispose();
        super.paintComponent(g);

        // Placeholder
        if (getText().isEmpty() && placeholder != null && !placeholder.isEmpty()) {
            Graphics2D gPlaceholder = (Graphics2D) g.create();
            gPlaceholder.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            gPlaceholder.setColor(ThemeManager.getTextMutedColor());
            gPlaceholder.setFont(getFont());
            Insets insets = getInsets();
            FontMetrics fm = gPlaceholder.getFontMetrics();
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            gPlaceholder.drawString(placeholder, insets.left, y);
            gPlaceholder.dispose();
        }
    }
}
