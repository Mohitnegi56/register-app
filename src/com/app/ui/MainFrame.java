package com.app.ui;

import com.app.model.User;
import com.app.service.AuthService;
import com.app.service.UserService;
import com.app.ui.components.CustomButton;
import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final UserService userService;
    private final AuthService authService;

    private CardLayout cardLayout;
    private JPanel cardPanel;

    private DashboardPanel dashboardPanel;
    private UserManagementPanel userManagementPanel;
    private RegisterPanel registerPanel;
    private ProfilePanel profilePanel;
    private ResistorCalculatorPanel resistorPanel;

    private JLabel userStatusLabel;
    private JLabel roleBadgeLabel;
    private JToggleButton themeToggleBtn;

    public MainFrame() {
        super("Java Register Application & Management System");
        this.userService = new UserService();
        this.authService = new AuthService(userService);
        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(1000, 680));
        setLocationRelativeTo(null);

        // Main Container
        JPanel contentPane = new JPanel(new BorderLayout());
        contentPane.setBackground(ThemeManager.getBackgroundColor());

        // Header Navigation Bar
        JPanel headerBar = new JPanel(new BorderLayout(15, 0));
        headerBar.setBackground(ThemeManager.getPanelBackground());
        headerBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ThemeManager.BORDER_COLOR),
                new EmptyBorder(12, 25, 12, 25)
        ));

        // Brand & Title
        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);

        JLabel logoLabel = new JLabel("⚡ Register App");
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logoLabel.setForeground(ThemeManager.PRIMARY);

        brandPanel.add(logoLabel);

        // Header Right: User Info & Controls
        JPanel headerRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        headerRight.setOpaque(false);

        userStatusLabel = new JLabel("Guest User");
        userStatusLabel.setFont(ThemeManager.FONT_BOLD);
        userStatusLabel.setForeground(ThemeManager.getTextColor());

        roleBadgeLabel = new JLabel("USER");
        roleBadgeLabel.setFont(ThemeManager.FONT_SMALL);
        roleBadgeLabel.setForeground(Color.WHITE);
        roleBadgeLabel.setOpaque(true);
        roleBadgeLabel.setBackground(ThemeManager.PRIMARY);
        roleBadgeLabel.setBorder(new EmptyBorder(4, 8, 4, 8));

        themeToggleBtn = new JToggleButton("🌙 Dark");
        themeToggleBtn.setFont(ThemeManager.FONT_SMALL);
        themeToggleBtn.setFocusPainted(false);
        themeToggleBtn.setSelected(true);
        themeToggleBtn.addActionListener(e -> {
            boolean dark = themeToggleBtn.isSelected();
            ThemeManager.setDarkTheme(dark);
            themeToggleBtn.setText(dark ? "🌙 Dark" : "☀️ Light");
            applyThemeChanges();
        });

        CustomButton logoutBtn = new CustomButton("Logout", ThemeManager.ACCENT_DANGER, ThemeManager.ACCENT_DANGER.darker());
        logoutBtn.setMargin(new Insets(6, 14, 6, 14));
        logoutBtn.addActionListener(e -> handleLogout());

        headerRight.add(userStatusLabel);
        headerRight.add(roleBadgeLabel);
        headerRight.add(themeToggleBtn);
        headerRight.add(logoutBtn);

        headerBar.add(brandPanel, BorderLayout.WEST);
        headerBar.add(headerRight, BorderLayout.EAST);

        // Sidebar Navigation
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(ThemeManager.getPanelBackground());
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, ThemeManager.BORDER_COLOR),
                new EmptyBorder(20, 15, 20, 15)
        ));
        sidebar.setPreferredSize(new Dimension(220, 0));

        addNavButton(sidebar, "🏠 Dashboard", "DASHBOARD");
        addNavButton(sidebar, "👥 User Directory", "USERS");
        addNavButton(sidebar, "➕ Register User", "REGISTER");
        addNavButton(sidebar, "🔌 Resistor Calc", "RESISTOR");
        addNavButton(sidebar, "👤 My Profile", "PROFILE");

        // Center Card Panels
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        dashboardPanel = new DashboardPanel(userService, authService, this::switchTab);
        userManagementPanel = new UserManagementPanel(userService, authService);
        registerPanel = new RegisterPanel(authService, () -> switchTab("USERS"), () -> switchTab("DASHBOARD"));
        profilePanel = new ProfilePanel(userService, authService);
        resistorPanel = new ResistorCalculatorPanel();

        cardPanel.add(dashboardPanel, "DASHBOARD");
        cardPanel.add(userManagementPanel, "USERS");
        cardPanel.add(registerPanel, "REGISTER");
        cardPanel.add(resistorPanel, "RESISTOR");
        cardPanel.add(profilePanel, "PROFILE");

        contentPane.add(headerBar, BorderLayout.NORTH);
        contentPane.add(sidebar, BorderLayout.WEST);
        contentPane.add(cardPanel, BorderLayout.CENTER);

        setContentPane(contentPane);
    }

    private void addNavButton(JPanel sidebar, String title, String cardKey) {
        CustomButton navBtn = new CustomButton(title, ThemeManager.getCardBackground(), ThemeManager.PRIMARY);
        navBtn.setMaximumSize(new Dimension(190, 42));
        navBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        navBtn.addActionListener(e -> switchTab(cardKey));
        sidebar.add(navBtn);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
    }

    public void switchTab(String cardKey) {
        cardLayout.show(cardPanel, cardKey);
        if ("DASHBOARD".equals(cardKey)) {
            dashboardPanel.refreshData();
        } else if ("USERS".equals(cardKey)) {
            userManagementPanel.refreshUserTable();
        } else if ("PROFILE".equals(cardKey)) {
            profilePanel.loadProfileData();
        }
    }

    public void showLoginFlow() {
        setVisible(true);
        LoginDialog loginDialog = new LoginDialog(this, authService);
        loginDialog.setVisible(true);

        if (loginDialog.isLoginSuccessful()) {
            updateUserSessionUI();
            switchTab("DASHBOARD");
        } else if (loginDialog.isSwitchToRegister()) {
            switchTab("REGISTER");
        } else {
            if (!authService.isLoggedIn()) {
                System.exit(0);
            }
        }
    }

    private void updateUserSessionUI() {
        User current = authService.getCurrentUser();
        if (current != null) {
            userStatusLabel.setText(current.getFullName());
            roleBadgeLabel.setText(current.getRole().name());
            dashboardPanel.refreshData();
        }
    }

    private void handleLogout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to log out?", "Logout Confirmation", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            showLoginFlow();
        }
    }

    private void applyThemeChanges() {
        SwingUtilities.updateComponentTreeUI(this);
    }
}
