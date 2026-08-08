package com.app.ui;

import com.app.model.Resistor;
import com.app.model.Resistor.BandColor;
import com.app.ui.components.CardPanel;
import com.app.ui.components.CustomTextField;
import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class ResistorCalculatorPanel extends JPanel {

    private JComboBox<String> bandModeCombo;
    private JComboBox<BandColor> band1Combo;
    private JComboBox<BandColor> band2Combo;
    private JComboBox<BandColor> band3Combo;
    private JComboBox<BandColor> multiplierCombo;
    private JComboBox<BandColor> toleranceCombo;
    private JComboBox<BandColor> tempCoeffCombo;

    private JLabel resultValueLabel;
    private ResistorCanvas resistorCanvas;

    private CustomTextField smdInputField;
    private JLabel smdResultLabel;

    public ResistorCalculatorPanel() {
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Title
        JLabel title = new JLabel("Electronics Resistor Color Code & SMD Calculator");
        title.setFont(ThemeManager.FONT_TITLE);
        title.setForeground(ThemeManager.getTextColor());

        JPanel mainLayout = new JPanel(new BorderLayout(20, 20));
        mainLayout.setOpaque(false);

        // Top Section: Mode selector & Resistor Graphical Canvas
        CardPanel topCard = new CardPanel(new BorderLayout(15, 15));
        topCard.setBorder(new EmptyBorder(20, 25, 20, 25));

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        modePanel.setOpaque(false);
        JLabel modeLbl = new JLabel("Select Band Mode:");
        modeLbl.setFont(ThemeManager.FONT_BOLD);
        modeLbl.setForeground(ThemeManager.getTextColor());

        bandModeCombo = new JComboBox<>(new String[]{"4-Band Resistor", "5-Band Resistor", "6-Band Resistor"});
        bandModeCombo.setFont(ThemeManager.FONT_BOLD);
        bandModeCombo.addActionListener(e -> updateBandVisibility());

        modePanel.add(modeLbl);
        modePanel.add(bandModeCombo);

        resistorCanvas = new ResistorCanvas();
        resistorCanvas.setPreferredSize(new Dimension(600, 120));

        resultValueLabel = new JLabel("1.00 kΩ ±5%", SwingConstants.CENTER);
        resultValueLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        resultValueLabel.setForeground(ThemeManager.PRIMARY);

        topCard.add(modePanel, BorderLayout.NORTH);
        topCard.add(resistorCanvas, BorderLayout.CENTER);
        topCard.add(resultValueLabel, BorderLayout.SOUTH);

        // Center Section: Color Selectors Grid & SMD Lookup
        JPanel bottomGrid = new JPanel(new GridLayout(1, 2, 20, 20));
        bottomGrid.setOpaque(false);

        // Left: Band Color Selectors
        CardPanel selectorsCard = new CardPanel(new BorderLayout(10, 10));
        selectorsCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel selTitle = new JLabel("Band Color Selectors");
        selTitle.setFont(ThemeManager.FONT_HEADER);
        selTitle.setForeground(ThemeManager.getTextColor());

        JPanel comboGrid = new JPanel(new GridBagLayout());
        comboGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.weightx = 1.0;

        band1Combo = createColorCombo(false);
        band2Combo = createColorCombo(false);
        band3Combo = createColorCombo(false);
        multiplierCombo = createColorCombo(true);
        toleranceCombo = createToleranceCombo();
        tempCoeffCombo = createTempCoeffCombo();

        // Defaults
        band1Combo.setSelectedItem(BandColor.BROWN);
        band2Combo.setSelectedItem(BandColor.BLACK);
        band3Combo.setSelectedItem(BandColor.BLACK);
        multiplierCombo.setSelectedItem(BandColor.RED);
        toleranceCombo.setSelectedItem(BandColor.GOLD);
        tempCoeffCombo.setSelectedItem(BandColor.BROWN);

        addComboRow(comboGrid, "1st Digit Band:", band1Combo, 0, gbc);
        addComboRow(comboGrid, "2nd Digit Band:", band2Combo, 1, gbc);
        addComboRow(comboGrid, "3rd Digit Band:", band3Combo, 2, gbc);
        addComboRow(comboGrid, "Multiplier Band:", multiplierCombo, 3, gbc);
        addComboRow(comboGrid, "Tolerance Band:", toleranceCombo, 4, gbc);
        addComboRow(comboGrid, "Temp. Coefficient:", tempCoeffCombo, 5, gbc);

        selectorsCard.add(selTitle, BorderLayout.NORTH);
        selectorsCard.add(comboGrid, BorderLayout.CENTER);

        // Right: SMD Code Lookup Tool
        CardPanel smdCard = new CardPanel(new BorderLayout(15, 15));
        smdCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel smdTitle = new JLabel("SMD Resistor Code Calculator");
        smdTitle.setFont(ThemeManager.FONT_HEADER);
        smdTitle.setForeground(ThemeManager.getTextColor());

        JPanel smdForm = new JPanel(new GridBagLayout());
        smdForm.setOpaque(false);
        GridBagConstraints gbcS = new GridBagConstraints();
        gbcS.fill = GridBagConstraints.HORIZONTAL;
        gbcS.insets = new Insets(8, 8, 8, 8);
        gbcS.weightx = 1.0;
        gbcS.gridx = 0;

        JLabel smdHint = new JLabel("Enter 3-digit or 4-digit SMD Code (e.g. 103, 4702, 1R5, 0R05):");
        smdHint.setFont(ThemeManager.FONT_SMALL);
        smdHint.setForeground(ThemeManager.getTextMutedColor());

        smdInputField = new CustomTextField("103");
        smdInputField.setPreferredSize(new Dimension(200, 40));

        JButton calculateSmdBtn = new JButton("Calculate SMD Resistance");
        calculateSmdBtn.setFont(ThemeManager.FONT_BOLD);
        calculateSmdBtn.setBackground(ThemeManager.PRIMARY);
        calculateSmdBtn.setForeground(Color.WHITE);
        calculateSmdBtn.setFocusPainted(false);
        calculateSmdBtn.addActionListener(e -> calculateSmdCode());

        smdResultLabel = new JLabel("Resistance: 10 kΩ", SwingConstants.CENTER);
        smdResultLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        smdResultLabel.setForeground(ThemeManager.ACCENT_SUCCESS);

        gbcS.gridy = 0; smdForm.add(smdHint, gbcS);
        gbcS.gridy = 1; smdForm.add(smdInputField, gbcS);
        gbcS.gridy = 2; smdForm.add(calculateSmdBtn, gbcS);
        gbcS.gridy = 3; smdForm.add(smdResultLabel, gbcS);

        smdCard.add(smdTitle, BorderLayout.NORTH);
        smdCard.add(smdForm, BorderLayout.CENTER);

        bottomGrid.add(selectorsCard);
        bottomGrid.add(smdCard);

        mainLayout.add(topCard, BorderLayout.NORTH);
        mainLayout.add(bottomGrid, BorderLayout.CENTER);

        add(title, BorderLayout.NORTH);
        add(mainLayout, BorderLayout.CENTER);

        updateBandVisibility();
    }

    private JComboBox<BandColor> createColorCombo(boolean includeGoldSilver) {
        JComboBox<BandColor> combo = new JComboBox<>();
        for (BandColor c : BandColor.values()) {
            if (!includeGoldSilver && (c == BandColor.GOLD || c == BandColor.SILVER)) continue;
            combo.addItem(c);
        }
        combo.setFont(ThemeManager.FONT_REGULAR);
        combo.addActionListener(e -> recalculateResistor());
        return combo;
    }

    private JComboBox<BandColor> createToleranceCombo() {
        JComboBox<BandColor> combo = new JComboBox<>();
        for (BandColor c : BandColor.values()) {
            if (c.getTolerance() != null) combo.addItem(c);
        }
        combo.setFont(ThemeManager.FONT_REGULAR);
        combo.addActionListener(e -> recalculateResistor());
        return combo;
    }

    private JComboBox<BandColor> createTempCoeffCombo() {
        JComboBox<BandColor> combo = new JComboBox<>();
        for (BandColor c : BandColor.values()) {
            if (c.getTempCoeff() != null) combo.addItem(c);
        }
        combo.setFont(ThemeManager.FONT_REGULAR);
        combo.addActionListener(e -> recalculateResistor());
        return combo;
    }

    private void addComboRow(JPanel panel, String labelText, JComponent comp, int gridy, GridBagConstraints gbc) {
        gbc.gridx = 0; gbc.gridy = gridy; gbc.weightx = 0.4;
        JLabel label = new JLabel(labelText);
        label.setFont(ThemeManager.FONT_BOLD);
        label.setForeground(ThemeManager.getTextColor());
        panel.add(label, gbc);

        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(comp, gbc);
    }

    private void updateBandVisibility() {
        int index = bandModeCombo.getSelectedIndex();
        boolean is4Band = (index == 0);
        boolean is5Band = (index == 1);
        boolean is6Band = (index == 2);

        band3Combo.setEnabled(is5Band || is6Band);
        tempCoeffCombo.setEnabled(is6Band);

        recalculateResistor();
    }

    private void recalculateResistor() {
        if (bandModeCombo == null) return;
        int mode = bandModeCombo.getSelectedIndex();
        BandColor b1 = (BandColor) band1Combo.getSelectedItem();
        BandColor b2 = (BandColor) band2Combo.getSelectedItem();
        BandColor b3 = (BandColor) band3Combo.getSelectedItem();
        BandColor mult = (BandColor) multiplierCombo.getSelectedItem();
        BandColor tol = (BandColor) toleranceCombo.getSelectedItem();
        BandColor tc = (BandColor) tempCoeffCombo.getSelectedItem();

        String resultStr;
        if (mode == 0) { // 4-Band
            resultStr = Resistor.calculate4Band(b1, b2, mult, tol);
        } else if (mode == 1) { // 5-Band
            resultStr = Resistor.calculate5Band(b1, b2, b3, mult, tol);
        } else { // 6-Band
            resultStr = Resistor.calculate6Band(b1, b2, b3, mult, tol, tc);
        }

        resultValueLabel.setText(resultStr);
        if (resistorCanvas != null) {
            resistorCanvas.repaint();
        }
    }

    private void calculateSmdCode() {
        String code = smdInputField.getText().trim().toUpperCase();
        if (code.isEmpty()) {
            smdResultLabel.setText("Invalid Code");
            return;
        }

        try {
            if (code.contains("R")) { // e.g. 1R5 = 1.5 Ω, 0R05 = 0.05 Ω
                String numStr = code.replace('R', '.');
                double value = Double.parseDouble(numStr);
                smdResultLabel.setText("Resistance: " + Resistor.formatResistance(value));
            } else if (code.length() == 3) { // e.g. 103 -> 10 * 10^3 = 10,000 = 10k
                int digits = Integer.parseInt(code.substring(0, 2));
                int exp = Integer.parseInt(code.substring(2, 3));
                double value = digits * Math.pow(10, exp);
                smdResultLabel.setText("Resistance: " + Resistor.formatResistance(value));
            } else if (code.length() == 4) { // e.g. 4702 -> 470 * 10^2 = 47,000 = 47k
                int digits = Integer.parseInt(code.substring(0, 3));
                int exp = Integer.parseInt(code.substring(3, 4));
                double value = digits * Math.pow(10, exp);
                smdResultLabel.setText("Resistance: " + Resistor.formatResistance(value));
            } else {
                smdResultLabel.setText("Unknown Format");
            }
        } catch (NumberFormatException ex) {
            smdResultLabel.setText("Invalid Code Format");
        }
    }

    // Custom Canvas for drawing dynamic 3D-styled Resistor
    private class ResistorCanvas extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Background canvas
            g2.setColor(ThemeManager.getCardBackground());
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, 12, 12));

            // Wire Leads
            int centerY = h / 2;
            g2.setColor(new Color(180, 180, 180));
            g2.setStroke(new BasicStroke(6.0f));
            g2.drawLine(20, centerY, w - 20, centerY);

            // Resistor Body
            int bodyW = 340;
            int bodyH = 60;
            int bodyX = (w - bodyW) / 2;
            int bodyY = centerY - (bodyH / 2);

            g2.setColor(new Color(235, 215, 175)); // Beige resistor body
            g2.fill(new RoundRectangle2D.Float(bodyX, bodyY, bodyW, bodyH, 20, 20));

            // Resistor Body Outer Border
            g2.setColor(new Color(160, 130, 90));
            g2.setStroke(new BasicStroke(2.0f));
            g2.draw(new RoundRectangle2D.Float(bodyX, bodyY, bodyW, bodyH, 20, 20));

            // Draw Bands
            int mode = bandModeCombo != null ? bandModeCombo.getSelectedIndex() : 0;
            BandColor b1 = (BandColor) band1Combo.getSelectedItem();
            BandColor b2 = (BandColor) band2Combo.getSelectedItem();
            BandColor b3 = (BandColor) band3Combo.getSelectedItem();
            BandColor mult = (BandColor) multiplierCombo.getSelectedItem();
            BandColor tol = (BandColor) toleranceCombo.getSelectedItem();
            BandColor tc = (BandColor) tempCoeffCombo.getSelectedItem();

            int bandW = 16;

            if (mode == 0) { // 4-Band
                drawBand(g2, bodyX + 40, bodyY, bandW, bodyH, b1);
                drawBand(g2, bodyX + 90, bodyY, bandW, bodyH, b2);
                drawBand(g2, bodyX + 160, bodyY, bandW, bodyH, mult);
                drawBand(g2, bodyX + 270, bodyY, bandW, bodyH, tol);
            } else if (mode == 1) { // 5-Band
                drawBand(g2, bodyX + 35, bodyY, bandW, bodyH, b1);
                drawBand(g2, bodyX + 80, bodyY, bandW, bodyH, b2);
                drawBand(g2, bodyX + 125, bodyY, bandW, bodyH, b3);
                drawBand(g2, bodyX + 185, bodyY, bandW, bodyH, mult);
                drawBand(g2, bodyX + 270, bodyY, bandW, bodyH, tol);
            } else { // 6-Band
                drawBand(g2, bodyX + 30, bodyY, bandW, bodyH, b1);
                drawBand(g2, bodyX + 70, bodyY, bandW, bodyH, b2);
                drawBand(g2, bodyX + 110, bodyY, bandW, bodyH, b3);
                drawBand(g2, bodyX + 160, bodyY, bandW, bodyH, mult);
                drawBand(g2, bodyX + 230, bodyY, bandW, bodyH, tol);
                drawBand(g2, bodyX + 285, bodyY, bandW, bodyH, tc);
            }

            g2.dispose();
        }

        private void drawBand(Graphics2D g2, int x, int y, int w, int h, BandColor color) {
            if (color == null) return;
            g2.setColor(color.getColor());
            g2.fillRect(x, y, w, h);
            g2.setColor(new Color(0, 0, 0, 40));
            g2.drawRect(x, y, w, h);
        }
    }
}
