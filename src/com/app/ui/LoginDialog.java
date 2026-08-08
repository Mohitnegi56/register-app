package com.app.ui;

import com.app.service.AuthService;
import com.app.ui.components.CustomButton;
import com.app.ui.components.CustomTextField;
import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public class LoginDialog extends JDialog {
    private final AuthService authService;
    private CustomTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private boolean loginSuccessful = false;
    private boolean switchToRegister = false;

    public LoginDialog(Frame parent, AuthService authService) {
        super(parent, "Login - Register App", true);
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setSize(440, 520);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(ThemeManager.getPanelBackground());
        mainPanel.setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Welcome Back");
        titleLabel.setFont(ThemeManager.FONT_TITLE);
        titleLabel.setForeground(ThemeManager.getTextColor());
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitleLabel = new JLabel("Sign in to access your register app dashboard");
        subtitleLabel.setFont(ThemeManager.FONT_REGULAR);
        subtitleLabel.setForeground(ThemeManager.getTextMutedColor());
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        headerPanel.add(titleLabel);
        headerPanel.add(Box.createRigidArea(new Dimension(0, 6)));
        headerPanel.add(subtitleLabel);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0;
        gbc.weightx = 1.0;

        // Username / Email
        JLabel userLbl = new JLabel("Username or Email");
        userLbl.setFont(ThemeManager.FONT_BOLD);
        userLbl.setForeground(ThemeManager.getTextColor());
        gbc.gridy = 0;
        formPanel.add(userLbl, gbc);

        usernameField = new CustomTextField("e.g. admin or admin@registerapp.com");
        usernameField.setPreferredSize(new Dimension(350, 42));
        gbc.gridy = 1;
        formPanel.add(usernameField, gbc);

        // Password
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(ThemeManager.FONT_BOLD);
        passLbl.setForeground(ThemeManager.getTextColor());
        gbc.gridy = 2;
        formPanel.add(passLbl, gbc);

        JPanel passwordContainer = new JPanel(new BorderLayout(5, 0));
        passwordContainer.setOpaque(false);

        passwordField = new JPasswordField();
        passwordField.setFont(ThemeManager.FONT_REGULAR);
        passwordField.setBackground(ThemeManager.getCardBackground());
        passwordField.setForeground(ThemeManager.getTextColor());
        passwordField.setCaretColor(ThemeManager.PRIMARY);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BORDER_COLOR, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));
        passwordField.setPreferredSize(new Dimension(280, 42));

        JToggleButton togglePassword = new JToggleButton("Show");
        togglePassword.setFont(ThemeManager.FONT_SMALL);
        togglePassword.setFocusPainted(false);
        togglePassword.addActionListener(e -> {
            if (togglePassword.isSelected()) {
                passwordField.setEchoChar((char) 0);
                togglePassword.setText("Hide");
            } else {
                passwordField.setEchoChar('•');
                togglePassword.setText("Show");
            }
        });

        passwordContainer.add(passwordField, BorderLayout.CENTER);
        passwordContainer.add(togglePassword, BorderLayout.EAST);

        gbc.gridy = 3;
        formPanel.add(passwordContainer, gbc);

        // Status / Error message
        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(ThemeManager.FONT_SMALL);
        statusLabel.setForeground(ThemeManager.ACCENT_DANGER);
        gbc.gridy = 4;
        formPanel.add(statusLabel, gbc);

        // Buttons
        CustomButton loginBtn = new CustomButton("Sign In");
        loginBtn.setPreferredSize(new Dimension(350, 44));
        loginBtn.addActionListener(e -> performLogin());

        gbc.gridy = 5;
        formPanel.add(loginBtn, gbc);

        // Enter key listener
        KeyAdapter enterListener = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        };
        usernameField.addKeyListener(enterListener);
        passwordField.addKeyListener(enterListener);

        // Bottom Footer Panel: Quick Demo Credentials & Register Switch
        JPanel footerPanel = new JPanel();
        footerPanel.setLayout(new BoxLayout(footerPanel, BoxLayout.Y_AXIS));
        footerPanel.setOpaque(false);

        JPanel registerPrompt = new JPanel(new FlowLayout(FlowLayout.CENTER));
        registerPrompt.setOpaque(false);
        JLabel noAccLbl = new JLabel("Don't have an account?");
        noAccLbl.setForeground(ThemeManager.getTextMutedColor());
        noAccLbl.setFont(ThemeManager.FONT_SMALL);

        JButton createAccBtn = new JButton("Create Account");
        createAccBtn.setFont(ThemeManager.FONT_BOLD);
        createAccBtn.setForeground(ThemeManager.PRIMARY);
        createAccBtn.setContentAreaFilled(false);
        createAccBtn.setBorderPainted(false);
        createAccBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        createAccBtn.addActionListener(e -> {
            switchToRegister = true;
            dispose();
        });

        registerPrompt.add(noAccLbl);
        registerPrompt.add(createAccBtn);

        // Quick Admin / User quick-fill tip
        JPanel hintPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        hintPanel.setOpaque(false);
        JLabel hintLabel = new JLabel("Default Admin: admin / Admin@123");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLabel.setForeground(ThemeManager.getTextMutedColor());
        hintPanel.add(hintLabel);

        footerPanel.add(registerPrompt);
        footerPanel.add(hintPanel);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        AuthService.AuthResult result = authService.login(username, password);
        if (result == AuthService.AuthResult.SUCCESS) {
            loginSuccessful = true;
            dispose();
        } else {
            statusLabel.setText(result.getMessage());
            statusLabel.setForeground(ThemeManager.ACCENT_DANGER);
        }
    }

    public boolean isLoginSuccessful() { return loginSuccessful; }
    public boolean isSwitchToRegister() { return switchToRegister; }
}
