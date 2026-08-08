package com.app.model;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.Map;

public class Resistor {
    
    public enum BandColor {
        BLACK("Black", 0, 1.0, null, null, new Color(30, 30, 30)),
        BROWN("Brown", 1, 10.0, "±1%", "100 ppm/K", new Color(139, 69, 19)),
        RED("Red", 2, 100.0, "±2%", "50 ppm/K", new Color(220, 20, 60)),
        ORANGE("Orange", 3, 1000.0, null, "15 ppm/K", new Color(255, 140, 0)),
        YELLOW("Yellow", 4, 10000.0, null, "25 ppm/K", new Color(241, 196, 15)),
        GREEN("Green", 5, 100000.0, "±0.5%", "20 ppm/K", new Color(46, 204, 113)),
        BLUE("Blue", 6, 1000000.0, "±0.25%", "10 ppm/K", new Color(52, 152, 219)),
        VIOLET("Violet", 7, 10000000.0, "±0.1%", "5 ppm/K", new Color(155, 89, 182)),
        GREY("Grey", 8, 100000000.0, "±0.05%", "1 ppm/K", new Color(127, 140, 141)),
        WHITE("White", 9, 1000000000.0, null, null, new Color(245, 245, 245)),
        GOLD("Gold", -1, 0.1, "±5%", null, new Color(212, 175, 55)),
        SILVER("Silver", -2, 0.01, "±10%", null, new Color(192, 192, 192));

        private final String name;
        private final int digit;
        private final double multiplier;
        private final String tolerance;
        private final String tempCoeff;
        private final Color color;

        BandColor(String name, int digit, double multiplier, String tolerance, String tempCoeff, Color color) {
            this.name = name;
            this.digit = digit;
            this.multiplier = multiplier;
            this.tolerance = tolerance;
            this.tempCoeff = tempCoeff;
            this.color = color;
        }

        public String getName() { return name; }
        public int getDigit() { return digit; }
        public double getMultiplier() { return multiplier; }
        public String getTolerance() { return tolerance; }
        public String getTempCoeff() { return tempCoeff; }
        public Color getColor() { return color; }

        @Override
        public String toString() { return name; }
    }

    public static String calculate4Band(BandColor band1, BandColor band2, BandColor multiplier, BandColor tolerance) {
        if (band1.getDigit() < 0 || band2.getDigit() < 0) return "Invalid Digits";
        long digits = band1.getDigit() * 10L + band2.getDigit();
        double resistance = digits * multiplier.getMultiplier();
        String tolStr = tolerance.getTolerance() != null ? tolerance.getTolerance() : "±20%";
        return formatResistance(resistance) + " " + tolStr;
    }

    public static String calculate5Band(BandColor band1, BandColor band2, BandColor band3, BandColor multiplier, BandColor tolerance) {
        if (band1.getDigit() < 0 || band2.getDigit() < 0 || band3.getDigit() < 0) return "Invalid Digits";
        long digits = band1.getDigit() * 100L + band2.getDigit() * 10L + band3.getDigit();
        double resistance = digits * multiplier.getMultiplier();
        String tolStr = tolerance.getTolerance() != null ? tolerance.getTolerance() : "±20%";
        return formatResistance(resistance) + " " + tolStr;
    }

    public static String calculate6Band(BandColor band1, BandColor band2, BandColor band3, BandColor multiplier, BandColor tolerance, BandColor tempCoeff) {
        String resStr = calculate5Band(band1, band2, band3, multiplier, tolerance);
        String tcStr = tempCoeff.getTempCoeff() != null ? tempCoeff.getTempCoeff() : "N/A";
        return resStr + " (" + tcStr + ")";
    }

    public static String formatResistance(double ohms) {
        if (ohms >= 1_000_000_000) {
            return String.format("%.2f GΩ", ohms / 1_000_000_000.0);
        } else if (ohms >= 1_000_000) {
            return String.format("%.2f MΩ", ohms / 1_000_000.0);
        } else if (ohms >= 1_000) {
            return String.format("%.2f kΩ", ohms / 1_000.0);
        } else {
            return String.format("%.2f Ω", ohms);
        }
    }
}
