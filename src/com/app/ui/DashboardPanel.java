package com.app.ui;

import com.app.model.User;
import com.app.service.AuthService;
import com.app.service.UserService;
import com.app.ui.components.CardPanel;
import com.app.ui.components.CustomButton;
import com.app.ui.theme.ThemeManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

public class DashboardPanel extends JPanel {
    private final UserService userService;
    private final AuthService authService;
    private final Consumer<String> tabSwitcher;

    private JLabel totalUsersVal;
    private JLabel activeUsersVal;
    private JLabel adminUsersVal;
    private JLabel welcomeLabel;
    private JPanel activityFeedPanel;

    public DashboardPanel(UserService userService, AuthService authService, Consumer<String> tabSwitcher) {
        this.userService = userService;
        this.authService = authService;
        this.tabSwitcher = tabSwitcher;
        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout(20, 20));
        setBackground(ThemeManager.getBackgroundColor());
        setBorder(new EmptyBorder(25, 30, 25, 30));

        // Top Banner
        JPanel bannerPanel = new JPanel(new BorderLayout(15, 10));
        bannerPanel.setOpaque(false);

        User current = authService.getCurrentUser();
        String name = current != null ? current.getFullName() : "User";
        welcomeLabel = new JLabel("Welcome back, " + name + "!");
        welcomeLabel.setFont(ThemeManager.FONT_TITLE);
        welcomeLabel.setForeground(ThemeManager.getTextColor());

        JLabel subTitle = new JLabel("Here is an overview of your Java Register Application metrics & activity");
        subTitle.setFont(ThemeManager.FONT_REGULAR);
        subTitle.setForeground(ThemeManager.getTextMutedColor());

        bannerPanel.add(welcomeLabel, BorderLayout.NORTH);
        bannerPanel.add(subTitle, BorderLayout.SOUTH);

        // Center Content: Cards Grid & Activity Feed
        JPanel mainContent = new JPanel(new BorderLayout(20, 20));
        mainContent.setOpaque(false);

        // Grid of 4 Stat Cards
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 15, 15));
        statsGrid.setOpaque(false);

        totalUsersVal = new JLabel("0", SwingConstants.CENTER);
        activeUsersVal = new JLabel("0", SwingConstants.CENTER);
        adminUsersVal = new JLabel("0", SwingConstants.CENTER);
        JLabel systemStatusVal = new JLabel("ONLINE", SwingConstants.CENTER);

        statsGrid.add(createStatCard("Total Registered Users", totalUsersVal, ThemeManager.PRIMARY));
        statsGrid.add(createStatCard("Active Accounts", activeUsersVal, ThemeManager.ACCENT_SUCCESS));
        statsGrid.add(createStatCard("Admin Privileges", adminUsersVal, ThemeManager.ACCENT_WARNING));
        statsGrid.add(createStatCard("System Engine", systemStatusVal, new Color(14, 165, 233)));

        // Lower Section: Quick Action Buttons & Activity Log
        JPanel lowerGrid = new JPanel(new GridLayout(1, 2, 20, 20));
        lowerGrid.setOpaque(false);

        // Quick Actions Card
        CardPanel quickActionsCard = new CardPanel(new BorderLayout(15, 15));
        quickActionsCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel qaTitle = new JLabel("Quick Management Shortcuts");
        qaTitle.setFont(ThemeManager.FONT_HEADER);
        qaTitle.setForeground(ThemeManager.getTextColor());

        JPanel qaBtnGrid = new JPanel(new GridLayout(2, 2, 12, 12));
        qaBtnGrid.setOpaque(false);

        CustomButton btnManage = new CustomButton("Manage Users", ThemeManager.PRIMARY, ThemeManager.PRIMARY_HOVER);
        btnManage.addActionListener(e -> tabSwitcher.accept("USERS"));

        CustomButton btnAdd = new CustomButton("Register User", ThemeManager.ACCENT_SUCCESS, ThemeManager.ACCENT_SUCCESS.darker());
        btnAdd.addActionListener(e -> tabSwitcher.accept("REGISTER"));

        CustomButton btnResistor = new CustomButton("Resistor Calculator", new Color(147, 51, 234), new Color(126, 34, 206));
        btnResistor.addActionListener(e -> tabSwitcher.accept("RESISTOR"));

        CustomButton btnProfile = new CustomButton("My Profile", ThemeManager.DARK_CARD_BG, ThemeManager.BORDER_COLOR);
        btnProfile.addActionListener(e -> tabSwitcher.accept("PROFILE"));

        qaBtnGrid.add(btnManage);
        qaBtnGrid.add(btnAdd);
        qaBtnGrid.add(btnResistor);
        qaBtnGrid.add(btnProfile);

        quickActionsCard.add(qaTitle, BorderLayout.NORTH);
        quickActionsCard.add(qaBtnGrid, BorderLayout.CENTER);

        // Recent Activity Card
        CardPanel activityCard = new CardPanel(new BorderLayout(15, 15));
        activityCard.setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel actTitle = new JLabel("System Audit & Activity Log");
        actTitle.setFont(ThemeManager.FONT_HEADER);
        actTitle.setForeground(ThemeManager.getTextColor());

        activityFeedPanel = new JPanel();
        activityFeedPanel.setLayout(new BoxLayout(activityFeedPanel, BoxLayout.Y_AXIS));
        activityFeedPanel.setOpaque(false);

        JScrollPane actScroll = new JScrollPane(activityFeedPanel);
        actScroll.setBorder(null);
        actScroll.setOpaque(false);
        actScroll.getViewport().setOpaque(false);

        activityCard.add(actTitle, BorderLayout.NORTH);
        activityCard.add(actScroll, BorderLayout.CENTER);

        lowerGrid.add(quickActionsCard);
        lowerGrid.add(activityCard);

        mainContent.add(statsGrid, BorderLayout.NORTH);
        mainContent.add(lowerGrid, BorderLayout.CENTER);

        add(bannerPanel, BorderLayout.NORTH);
        add(mainContent, BorderLayout.CENTER);

        refreshData();
    }

    private CardPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        CardPanel card = new CardPanel(new BorderLayout(10, 10));
        card.setBorder(new EmptyBorder(18, 18, 18, 18));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(ThemeManager.FONT_SMALL);
        titleLbl.setForeground(ThemeManager.getTextMutedColor());

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(accentColor);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        User current = authService.getCurrentUser();
        if (current != null) {
            welcomeLabel.setText("Welcome back, " + current.getFullName() + "!");
        }

        int total = userService.getTotalCount();
        long active = userService.getActiveCount();
        long admin = userService.getAdminCount();

        totalUsersVal.setText(String.valueOf(total));
        activeUsersVal.setText(String.valueOf(active));
        adminUsersVal.setText(String.valueOf(admin));

        activityFeedPanel.removeAll();
        addActivityItem("Logged in as " + (current != null ? current.getUsername() : "Guest") + " (" + (current != null ? current.getRole() : "N/A") + ")");
        addActivityItem("Data storage loaded (" + total + " user accounts)");
        addActivityItem("Security Encryption Engine: PBKDF2/SHA-256 Active");
        addActivityItem("Java Swing UI rendering operational");

        activityFeedPanel.revalidate();
        activityFeedPanel.repaint();
    }

    private void addActivityItem(String text) {
        JPanel item = new JPanel(new BorderLayout(5, 5));
        item.setOpaque(false);
        item.setBorder(new EmptyBorder(6, 0, 6, 0));

        JLabel bullet = new JLabel("• ");
        bullet.setForeground(ThemeManager.PRIMARY);
        bullet.setFont(ThemeManager.FONT_BOLD);

        JLabel txtLabel = new JLabel(text);
        txtLabel.setFont(ThemeManager.FONT_SMALL);
        txtLabel.setForeground(ThemeManager.getTextColor());

        item.add(bullet, BorderLayout.WEST);
        item.add(txtLabel, BorderLayout.CENTER);

        activityFeedPanel.add(item);
    }
}
