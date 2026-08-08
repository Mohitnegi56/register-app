package com.app.ui;

import com.app.model.User;
import com.app.service.AuthService;
import com.app.service.UserService;
import com.app.ui.components.CardPanel;
import com.app.ui.components.CustomButton;
import com.app.ui.components.CustomTextField;
import com.app.ui.theme.ThemeManager;
import com.app.util.ValidationUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ProfilePanel extends JPanel {
    private final UserService userService;
    private final AuthService authService;

    private CustomTextField fullNameField;
    private CustomTextField emailField;
    private CustomTextField phoneField;
    private JLabel usernameLabel;
    private JLabel roleLabel;
    private JLabel createdLabel;

    private JPasswordField currentPassField;
    private JPasswordField newPassField;
    private JPasswordField confirmPassField;

    public ProfilePanel(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top Banner
        JLabel title = new JLabel("My Account Profile");
        title.setFont(ThemeManager.FONT_TITLE);
        title.setForeground(ThemeManager.getTextColor());

        JPanel mainGrid = new JPanel(new GridLayout(1, 2, 20, 20));
        mainGrid.setOpaque(false);

        // Left Card: Personal Details
        CardPanel detailsCard = new CardPanel(new BorderLayout(15, 15));
        detailsCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel detailsTitle = new JLabel("Personal Information");
        detailsTitle.setFont(ThemeManager.FONT_HEADER);
        detailsTitle.setForeground(ThemeManager.getTextColor());

        JPanel detailsForm = new JPanel(new GridBagLayout());
        detailsForm.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.weightx = 1.0;
        gbc.gridx = 0;

        // Info Labels
        usernameLabel = new JLabel("Username: -");
        usernameLabel.setFont(ThemeManager.FONT_BOLD);
        usernameLabel.setForeground(ThemeManager.PRIMARY);

        roleLabel = new JLabel("Role: -");
        roleLabel.setFont(ThemeManager.FONT_BOLD);
        roleLabel.setForeground(ThemeManager.ACCENT_SUCCESS);

        createdLabel = new JLabel("Member Since: -");
        createdLabel.setFont(ThemeManager.FONT_SMALL);
        createdLabel.setForeground(ThemeManager.getTextMutedColor());

        gbc.gridy = 0; detailsForm.add(usernameLabel, gbc);
        gbc.gridy = 1; detailsForm.add(roleLabel, gbc);
        gbc.gridy = 2; detailsForm.add(createdLabel, gbc);
        gbc.gridy = 3; detailsForm.add(new JSeparator(), gbc);

        // Editable fields
        gbc.gridy = 4; detailsForm.add(new JLabel("Full Name:"), gbc);
        fullNameField = new CustomTextField();
        gbc.gridy = 5; detailsForm.add(fullNameField, gbc);

        gbc.gridy = 6; detailsForm.add(new JLabel("Email Address:"), gbc);
        emailField = new CustomTextField();
        gbc.gridy = 7; detailsForm.add(emailField, gbc);

        gbc.gridy = 8; detailsForm.add(new JLabel("Phone Number:"), gbc);
        phoneField = new CustomTextField();
        gbc.gridy = 9; detailsForm.add(phoneField, gbc);

        CustomButton saveDetailsBtn = new CustomButton("Save Profile Changes", ThemeManager.PRIMARY, ThemeManager.PRIMARY_HOVER);
        saveDetailsBtn.addActionListener(e -> handleSaveProfile());
        gbc.gridy = 10; detailsForm.add(saveDetailsBtn, gbc);

        detailsCard.add(detailsTitle, BorderLayout.NORTH);
        detailsCard.add(detailsForm, BorderLayout.CENTER);

        // Right Card: Change Password Form
        CardPanel passCard = new CardPanel(new BorderLayout(15, 15));
        passCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel passTitle = new JLabel("Change Account Password");
        passTitle.setFont(ThemeManager.FONT_HEADER);
        passTitle.setForeground(ThemeManager.getTextColor());

        JPanel passForm = new JPanel(new GridBagLayout());
        passForm.setOpaque(false);
        GridBagConstraints gbcP = new GridBagConstraints();
        gbcP.fill = GridBagConstraints.HORIZONTAL;
        gbcP.insets = new Insets(6, 6, 6, 6);
        gbcP.weightx = 1.0;
        gbcP.gridx = 0;

        gbcP.gridy = 0; passForm.add(new JLabel("Current Password:"), gbcP);
        currentPassField = createPasswordField();
        gbcP.gridy = 1; passForm.add(currentPassField, gbcP);

        gbcP.gridy = 2; passForm.add(new JLabel("New Password:"), gbcP);
        newPassField = createPasswordField();
        gbcP.gridy = 3; passForm.add(newPassField, gbcP);

        gbcP.gridy = 4; passForm.add(new JLabel("Confirm New Password:"), gbcP);
        confirmPassField = createPasswordField();
        gbcP.gridy = 5; passForm.add(confirmPassField, gbcP);

        CustomButton changePassBtn = new CustomButton("Update Password", ThemeManager.ACCENT_SUCCESS, ThemeManager.ACCENT_SUCCESS.darker());
        changePassBtn.addActionListener(e -> handleChangePassword());
        gbcP.gridy = 6; passForm.add(changePassBtn, gbcP);

        passCard.add(passTitle, BorderLayout.NORTH);
        passCard.add(passForm, BorderLayout.CENTER);

        mainGrid.add(detailsCard);
        mainGrid.add(passCard);

        add(title, BorderLayout.NORTH);
        add(mainGrid, BorderLayout.CENTER);

        loadProfileData();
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
        pf.setPreferredSize(new Dimension(240, 38));
        return pf;
    }

    public void loadProfileData() {
        User user = authService.getCurrentUser();
        if (user != null) {
            usernameLabel.setText("Username: " + user.getUsername());
            roleLabel.setText("Role: " + user.getRole().getDisplayName());
            createdLabel.setText("Member Since: " + user.getCreatedAt());

            fullNameField.setText(user.getFullName());
            emailField.setText(user.getEmail());
            phoneField.setText(user.getPhone() != null ? user.getPhone() : "");
        }
    }

    private void handleSaveProfile() {
        User user = authService.getCurrentUser();
        if (user == null) return;

        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (fullName.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full Name and Email fields cannot be blank.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!ValidationUtil.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Invalid email address format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);

        boolean updated = userService.updateUser(user);
        if (updated) {
            JOptionPane.showMessageDialog(this, "Profile information updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update profile details.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleChangePassword() {
        User user = authService.getCurrentUser();
        if (user == null) return;

        String currentPass = new String(currentPassField.getPassword());
        String newPass = new String(newPassField.getPassword());
        String confirmPass = new String(confirmPassField.getPassword());

        if (currentPass.isEmpty() || newPass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter current and new passwords.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPass.equals(confirmPass)) {
            JOptionPane.showMessageDialog(this, "New passwords do not match!", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (newPass.length() < 6) {
            JOptionPane.showMessageDialog(this, "New password must be at least 6 characters long.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean success = userService.changePassword(user.getId(), currentPass, newPass);
        if (success) {
            JOptionPane.showMessageDialog(this, "Password changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            currentPassField.setText("");
            newPassField.setText("");
            confirmPassField.setText("");
        } else {
            JOptionPane.showMessageDialog(this, "Incorrect current password. Change failed.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
