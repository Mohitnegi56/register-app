package com.app.ui;

import com.app.model.Role;
import com.app.model.User;
import com.app.service.AuthService;
import com.app.service.UserService;
import com.app.ui.components.CardPanel;
import com.app.ui.components.CustomButton;
import com.app.ui.components.CustomTextField;
import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementPanel extends JPanel {
    private final UserService userService;
    private final AuthService authService;

    private JTable userTable;
    private DefaultTableModel tableModel;
    private CustomTextField searchField;
    private JComboBox<String> roleFilterCombo;
    private JLabel totalRecordsLabel;

    public UserManagementPanel(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Header and Search Bar Container
        JPanel topPanel = new JPanel(new BorderLayout(15, 15));
        topPanel.setOpaque(false);

        JLabel title = new JLabel("User Account Directory & Management");
        title.setFont(ThemeManager.FONT_TITLE);
        title.setForeground(ThemeManager.getTextColor());

        // Search & Filter Toolbar
        CardPanel filterCard = new CardPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        
        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(ThemeManager.FONT_BOLD);
        searchLbl.setForeground(ThemeManager.getTextColor());

        searchField = new CustomTextField("Search name, username, email...");
        searchField.setPreferredSize(new Dimension(280, 36));

        JLabel filterLbl = new JLabel("Filter Role:");
        filterLbl.setFont(ThemeManager.FONT_BOLD);
        filterLbl.setForeground(ThemeManager.getTextColor());

        roleFilterCombo = new JComboBox<>(new String[]{"All Roles", "ADMIN", "MANAGER", "USER"});
        roleFilterCombo.setFont(ThemeManager.FONT_REGULAR);
        roleFilterCombo.setPreferredSize(new Dimension(140, 36));

        CustomButton refreshBtn = new CustomButton("Refresh", ThemeManager.DARK_CARD_BG, ThemeManager.BORDER_COLOR);
        refreshBtn.addActionListener(e -> refreshUserTable());

        filterCard.add(searchLbl);
        filterCard.add(searchField);
        filterCard.add(filterLbl);
        filterCard.add(roleFilterCombo);
        filterCard.add(refreshBtn);

        topPanel.add(title, BorderLayout.NORTH);
        topPanel.add(filterCard, BorderLayout.SOUTH);

        // Document Listener for live search
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshUserTable(); }
            public void removeUpdate(DocumentEvent e) { refreshUserTable(); }
            public void changedUpdate(DocumentEvent e) { refreshUserTable(); }
        });
        roleFilterCombo.addActionListener(e -> refreshUserTable());

        // Table Panel setup
        CardPanel tableCard = new CardPanel(new BorderLayout());
        tableCard.setBorder(new EmptyBorder(15, 15, 15, 15));

        String[] columns = {"User ID", "Username", "Full Name", "Email Address", "Role", "Status", "Phone", "Created Date", "Last Login"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        userTable = new JTable(tableModel);
        userTable.setFont(ThemeManager.FONT_REGULAR);
        userTable.setRowHeight(36);
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userTable.getTableHeader().setFont(ThemeManager.FONT_BOLD);
        userTable.getTableHeader().setBackground(ThemeManager.getCardBackground());
        userTable.getTableHeader().setForeground(ThemeManager.getTextColor());

        // Custom Cell Styling
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        userTable.getColumnModel().getColumn(4).setCellRenderer(centerRenderer); // Role
        userTable.getColumnModel().getColumn(5).setCellRenderer(centerRenderer); // Status

        JScrollPane tableScroll = new JScrollPane(userTable);
        tableScroll.setBorder(null);

        // Action Toolbar (Edit Role, Toggle Active, Delete)
        JPanel actionToolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        actionToolbar.setOpaque(false);

        totalRecordsLabel = new JLabel("Total Accounts: 0");
        totalRecordsLabel.setFont(ThemeManager.FONT_BOLD);
        totalRecordsLabel.setForeground(ThemeManager.getTextMutedColor());

        CustomButton btnToggleStatus = new CustomButton("Toggle Active/Disable", ThemeManager.ACCENT_WARNING, ThemeManager.ACCENT_WARNING.darker());
        btnToggleStatus.addActionListener(e -> handleToggleStatus());

        CustomButton btnChangeRole = new CustomButton("Change Role", ThemeManager.PRIMARY, ThemeManager.PRIMARY_HOVER);
        btnChangeRole.addActionListener(e -> handleChangeRole());

        CustomButton btnDelete = new CustomButton("Delete User", ThemeManager.ACCENT_DANGER, ThemeManager.ACCENT_DANGER.darker());
        btnDelete.addActionListener(e -> handleDeleteUser());

        actionToolbar.add(totalRecordsLabel);
        actionToolbar.add(Box.createHorizontalStrut(20));
        actionToolbar.add(btnToggleStatus);
        actionToolbar.add(btnChangeRole);
        actionToolbar.add(btnDelete);

        tableCard.add(tableScroll, BorderLayout.CENTER);
        tableCard.add(actionToolbar, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);

        refreshUserTable();
    }

    public void refreshUserTable() {
        tableModel.setRowCount(0);
        String query = searchField.getText().trim();
        String selectedRoleStr = (String) roleFilterCombo.getSelectedItem();
        Role filterRole = null;
        if (selectedRoleStr != null && !selectedRoleStr.startsWith("All")) {
            filterRole = Role.valueOf(selectedRoleStr);
        }

        List<User> users = userService.searchUsers(query, filterRole);
        for (User u : users) {
            Object[] row = new Object[]{
                    u.getId().substring(0, 8) + "...",
                    u.getUsername(),
                    u.getFullName(),
                    u.getEmail(),
                    u.getRole().getDisplayName(),
                    u.isActive() ? "ACTIVE" : "DISABLED",
                    u.getPhone() != null ? u.getPhone() : "-",
                    u.getCreatedAt(),
                    u.getLastLogin() != null ? u.getLastLogin() : "Never"
            };
            tableModel.addRow(row);
        }
        totalRecordsLabel.setText("Showing: " + users.size() + " accounts");
    }

    private User getSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a user row from the table first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        return userService.findByUsername(username).orElse(null);
    }

    private void handleToggleStatus() {
        if (!checkAdminPermission()) return;
        User user = getSelectedUser();
        if (user != null) {
            if (user.getUsername().equals(authService.getCurrentUser().getUsername())) {
                JOptionPane.showMessageDialog(this, "You cannot disable your own active account!", "Action Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            boolean ok = userService.toggleUserStatus(user.getId());
            if (ok) {
                refreshUserTable();
            }
        }
    }

    private void handleChangeRole() {
        if (!checkAdminPermission()) return;
        User user = getSelectedUser();
        if (user != null) {
            Role newRole = (Role) JOptionPane.showInputDialog(
                    this,
                    "Select new role for " + user.getUsername() + ":",
                    "Change Role",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    Role.values(),
                    user.getRole()
            );
            if (newRole != null && newRole != user.getRole()) {
                userService.updateUserRole(user.getId(), newRole);
                refreshUserTable();
            }
        }
    }

    private void handleDeleteUser() {
        if (!checkAdminPermission()) return;
        User user = getSelectedUser();
        if (user != null) {
            if (user.getUsername().equals(authService.getCurrentUser().getUsername())) {
                JOptionPane.showMessageDialog(this, "You cannot delete your own logged-in account!", "Action Denied", JOptionPane.ERROR_MESSAGE);
                return;
            }
            int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to permanently delete user '" + user.getUsername() + "'?",
                    "Confirm User Deletion",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );
            if (confirm == JOptionPane.YES_OPTION) {
                userService.deleteUser(user.getId());
                refreshUserTable();
            }
        }
    }

    private boolean checkAdminPermission() {
        if (!authService.isAdmin()) {
            JOptionPane.showMessageDialog(this, "Admin privileges are required to perform this action.", "Permission Denied", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }
}
