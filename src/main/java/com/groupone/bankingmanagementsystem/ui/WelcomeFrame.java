package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.util.DBConnection;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/** First screen shown by the application: registration, customer login, admin login and exit. */
public final class WelcomeFrame extends JFrame {

    /**
     * Builds the welcome window.
     */
    public WelcomeFrame() {
        super("OLY BANK - Welcome");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        add(UiTheme.header("OLY BANK", "Banking Management System - academic simulation"), BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(4, 1, 0, 14));
        center.setBackground(UiTheme.BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(28, 130, 28, 130));

        JButton registerButton = UiTheme.button("Create Account");
        JButton customerButton = UiTheme.button("Customer Login");
        JButton adminButton = UiTheme.button("Admin Login");
        JButton exitButton = UiTheme.button("Exit");

        registerButton.addActionListener(event -> open(new RegisterFrame()));
        customerButton.addActionListener(event -> open(new CustomerLoginFrame()));
        adminButton.addActionListener(event -> open(new AdminLoginFrame()));
        exitButton.addActionListener(event -> dispose());

        center.add(registerButton);
        center.add(customerButton);
        center.add(adminButton);
        center.add(exitButton);
        add(center, BorderLayout.CENTER);

        JLabel status = new JLabel(databaseStatusText());
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setForeground(databaseAvailable() ? UiTheme.GREEN : UiTheme.RED);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setBackground(UiTheme.BACKGROUND);
        statusPanel.add(status);
        add(statusPanel, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(560, 520));
        UiTheme.center(this);
    }

    /**
     * Shows a new frame and hides the welcome screen.
     *
     * @param frame frame to show
     */
    private void open(JFrame frame) {
        frame.setVisible(true);
        dispose();
    }

    /**
     * @return true when MySQL is reachable with the current configuration
     */
    private boolean databaseAvailable() {
        return DBConnection.isAvailable();
    }

    /**
     * @return status label text for the footer
     */
    private String databaseStatusText() {
        return databaseAvailable()
                ? "Database connected"
                : "Database unavailable - check db.properties and MySQL";
    }
}
