package com.app.ui;

import com.app.model.Role;
import com.app.service.AuthService;
import com.app.ui.components.CardPanel;
import com.app.ui.components.CustomButton;
import com.app.ui.components.CustomTextField;
import com.app.ui.theme.ThemeManager;
import com.app.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

public class RegisterPanel extends JPanel {
    private final AuthService authService;
    private final Runnable onRegisterSuccess;
    private final Runnable onCancelToLogin;

    private CustomTextField usernameField;
    private CustomTextField fullNameField;
    private CustomTextField emailField;
    private CustomTextField phoneField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<Role> roleComboBox;
    private JComboBox<String> securityQuestionCombo;
    private CustomTextField securityAnswerField;

    private JProgressBar strengthBar;
    private JLabel strengthLabel;
    private JLabel statusLabel;

    public RegisterPanel(AuthService authService, Runnable onRegisterSuccess, Runnable onCancelToLogin) {
        this.authService = authService;
        this.onRegisterSuccess = onRegisterSuccess;
        this.onCancelToLogin = onCancelToLogin;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 40, 25, 40));

        // Center card wrapper
        CardPanel card = new CardPanel(new BorderLayout(20, 20));
        card.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Title Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel title = new JLabel("Create New Account");
        title.setFont(ThemeManager.FONT_TITLE);
        title.setForeground(ThemeManager.getTextColor());

        JLabel subtitle = new JLabel("Fill in details below to register a new user in the system");
        subtitle.setFont(ThemeManager.FONT_REGULAR);
        subtitle.setForeground(ThemeManager.getTextMutedColor());

        headerPanel.add(title, BorderLayout.NORTH);
        headerPanel.add(subtitle, BorderLayout.SOUTH);

        // Form Fields Container
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 10, 6, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        // Row 0: Full Name & Username
        addLabel(fieldsPanel, "Full Name *", 0, 0, gbc);
        fullNameField = new CustomTextField("John Doe");
        gbc.gridx = 0; gbc.gridy = 1;
        fieldsPanel.add(fullNameField, gbc);

        addLabel(fieldsPanel, "Username *", 1, 0, gbc);
        usernameField = new CustomTextField("johndoe123");
        gbc.gridx = 1; gbc.gridy = 1;
        fieldsPanel.add(usernameField, gbc);

        // Row 1: Email & Phone
        addLabel(fieldsPanel, "Email Address *", 0, 2, gbc);
        emailField = new CustomTextField("john@example.com");
        gbc.gridx = 0; gbc.gridy = 3;
        fieldsPanel.add(emailField, gbc);

        addLabel(fieldsPanel, "Phone Number", 1, 2, gbc);
        phoneField = new CustomTextField("+1 555-0199");
        gbc.gridx = 1; gbc.gridy = 3;
        fieldsPanel.add(phoneField, gbc);

        // Row 2: Role & Security Question
        addLabel(fieldsPanel, "Assign Role *", 0, 4, gbc);
        roleComboBox = new JComboBox<>(Role.values());
        roleComboBox.setFont(ThemeManager.FONT_REGULAR);
        roleComboBox.setPreferredSize(new Dimension(200, 38));
        gbc.gridx = 0; gbc.gridy = 5;
        fieldsPanel.add(roleComboBox, gbc);

        addLabel(fieldsPanel, "Security Question (Password Recovery) *", 1, 4, gbc);
        String[] questions = {
                "What is your primary programming language?",
                "What was your first pet's name?",
                "What city were you born in?",
                "What is your favorite book/movie?"
        };
        securityQuestionCombo = new JComboBox<>(questions);
        securityQuestionCombo.setFont(ThemeManager.FONT_REGULAR);
        securityQuestionCombo.setPreferredSize(new Dimension(200, 38));
        gbc.gridx = 1; gbc.gridy = 5;
        fieldsPanel.add(securityQuestionCombo, gbc);

        // Row 3: Security Answer
        addLabel(fieldsPanel, "Security Answer *", 0, 6, gbc);
        securityAnswerField = new CustomTextField("Your answer...");
        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        fieldsPanel.add(securityAnswerField, gbc);
        gbc.gridwidth = 1; // Reset

        // Row 4: Password & Confirm Password
        addLabel(fieldsPanel, "Password *", 0, 8, gbc);
        passwordField = createPasswordField();
        gbc.gridx = 0; gbc.gridy = 9;
        fieldsPanel.add(passwordField, gbc);

        addLabel(fieldsPanel, "Confirm Password *", 1, 8, gbc);
        confirmPasswordField = createPasswordField();
        gbc.gridx = 1; gbc.gridy = 9;
        fieldsPanel.add(confirmPasswordField, gbc);

        // Row 5: Password Strength Meter
        JPanel strengthPanel = new JPanel(new BorderLayout(10, 0));
        strengthPanel.setOpaque(false);
        strengthBar = new JProgressBar(0, 5);
        strengthBar.setValue(0);
        strengthBar.setPreferredSize(new Dimension(180, 8));
        strengthBar.setStringPainted(false);

        strengthLabel = new JLabel("Strength: -");
        strengthLabel.setFont(ThemeManager.FONT_SMALL);
        strengthLabel.setForeground(ThemeManager.getTextMutedColor());

        strengthPanel.add(strengthBar, BorderLayout.CENTER);
        strengthPanel.add(strengthLabel, BorderLayout.EAST);

        gbc.gridx = 0; gbc.gridy = 10; gbc.gridwidth = 2;
        fieldsPanel.add(strengthPanel, gbc);

        // Live strength updates
        passwordField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateStrength(); }
            public void removeUpdate(DocumentEvent e) { updateStrength(); }
            public void changedUpdate(DocumentEvent e) { updateStrength(); }
        });

        // Status Error Label
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(ThemeManager.FONT_BOLD);
        statusLabel.setForeground(ThemeManager.ACCENT_DANGER);
        gbc.gridx = 0; gbc.gridy = 11; gbc.gridwidth = 2;
        fieldsPanel.add(statusLabel, gbc);

        // Buttons Panel
        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        actionPanel.setOpaque(false);

        CustomButton cancelBtn = new CustomButton("Back / Cancel", ThemeManager.DARK_CARD_BG, ThemeManager.BORDER_COLOR);
        cancelBtn.addActionListener(e -> {
            if (onCancelToLogin != null) onCancelToLogin.run();
        });

        CustomButton registerBtn = new CustomButton("Complete Registration", ThemeManager.PRIMARY, ThemeManager.PRIMARY_HOVER);
        registerBtn.addActionListener(e -> performRegistration());

        actionPanel.add(cancelBtn);
        actionPanel.add(registerBtn);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(fieldsPanel, BorderLayout.CENTER);
        card.add(actionPanel, BorderLayout.SOUTH);

        // Wrap in scrollpane if screen height is small
        JScrollPane scrollPane = new JScrollPane(card);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        add(scrollPane, BorderLayout.CENTER);
    }

    private void addLabel(JPanel panel, String text, int gridx, int gridy, GridBagConstraints gbc) {
        JLabel label = new JLabel(text);
        label.setFont(ThemeManager.FONT_BOLD);
        label.setForeground(ThemeManager.getTextColor());
        gbc.gridx = gridx;
        gbc.gridy = gridy;
        panel.add(label, gbc);
    }

    private JPasswordField createPasswordField() {
        JPasswordField pf = new JPasswordField();
        pf.setFont(ThemeManager.FONT_REGULAR);
        pf.setBackground(ThemeManager.getCardBackground());
        pf.setForeground(ThemeManager.getTextColor());
        pf.setCaretColor(ThemeManager.PRIMARY);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        pf.setPreferredSize(new Dimension(220, 38));
        return pf;
    }

    private void updateStrength() {
        String pass = new String(passwordField.getPassword());
        ValidationUtil.Strength strength = ValidationUtil.calculatePasswordStrength(pass);
        strengthBar.setValue(strength.getScore());
        strengthBar.setForeground(Color.decode(strength.getHexColor()));
        strengthLabel.setText("Strength: " + strength.getLabel());
        strengthLabel.setForeground(Color.decode(strength.getHexColor()));
    }

    private void performRegistration() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();
        Role role = (Role) roleComboBox.getSelectedItem();
        String secQuestion = (String) securityQuestionCombo.getSelectedItem();
        String secAnswer = securityAnswerField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty() || password.isEmpty() || secAnswer.isEmpty()) {
            showError("Please fill in all mandatory fields (*).");
            return;
        }

        if (!ValidationUtil.isValidUsername(username)) {
            showError("Username must be 3-20 alphanumeric characters or underscores.");
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            showError("Invalid email address format.");
            return;
        }

        if (!ValidationUtil.isValidPhone(phone)) {
            showError("Invalid phone number format.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            showError("Passwords do not match!");
            return;
        }

        if (password.length() < 6) {
            showError("Password must be at least 6 characters long.");
            return;
        }

        boolean success = authService.register(username, fullName, email, password, role, phone, secQuestion, secAnswer);
        if (success) {
            JOptionPane.showMessageDialog(this,
                    "Account registered successfully! You can now log in.",
                    "Registration Complete",
                    JOptionPane.INFORMATION_MESSAGE);
            if (onRegisterSuccess != null) {
                onRegisterSuccess.run();
            }
        } else {
            showError("Registration failed. Username or email may already be registered.");
        }
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(ThemeManager.ACCENT_DANGER);
    }
}
