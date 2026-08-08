package com.app.util;

import java.util.regex.Pattern;

public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{3,20}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[0-9+()\\s-]{7,15}$");

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone == null || phone.trim().isEmpty() || PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public enum Strength {
        VERY_WEAK("Very Weak", 1, "#e74c3c"),
        WEAK("Weak", 2, "#e67e22"),
        MEDIUM("Medium", 3, "#f1c40f"),
        STRONG("Strong", 4, "#2ecc71"),
        VERY_STRONG("Very Strong", 5, "#27ae60");

        private final String label;
        private final int score;
        private final String hexColor;

        Strength(String label, int score, String hexColor) {
            this.label = label;
            this.score = score;
            this.hexColor = hexColor;
        }

        public String getLabel() { return label; }
        public int getScore() { return score; }
        public String getHexColor() { return hexColor; }
    }

    public static Strength calculatePasswordStrength(String password) {
        if (password == null || password.isEmpty()) return Strength.VERY_WEAK;
        int score = 0;
        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score++;

        if (score <= 2) return Strength.WEAK;
        if (score == 3 || score == 4) return Strength.MEDIUM;
        if (score == 5) return Strength.STRONG;
        return Strength.VERY_STRONG;
    }
}
