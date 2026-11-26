package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.service.AuthService;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Administrator login screen. */
public final class AdminLoginFrame extends JFrame {

    private final JTextField username = new JTextField(16);
    private final JPasswordField password = new JPasswordField(16);
    private final AuthService authService = new AuthService();

    /**
     * Builds the admin login form.
     */
    public AdminLoginFrame() {
        super("OLY BANK - Admin Login");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);
        add(UiTheme.header("Admin Login", "Administrator access only"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(10, 8, 10, 8);
        UiTheme.addFormRow(form, constraints, 0, "Username", username);
        UiTheme.addFormRow(form, constraints, 1, "Password", password);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton login = UiTheme.button("Login");
        JButton back = UiTheme.button("Back");
        login.addActionListener(event -> login());
        back.addActionListener(event -> returnToWelcome());
        buttons.add(login);
        buttons.add(back);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(540, 380));
        UiTheme.center(this);
    }

    /**
     * Authenticates the administrator and opens the admin dashboard.
     */
    private void login() {
        try {
            AdminSession session = authService.loginAdmin(
                    username.getText(), new String(password.getPassword()));
            new AdminDashboard(session).setVisible(true);
            dispose();
        } catch (BankingException exception) {
            UiTheme.showError(this, exception.getMessage());
            password.setText("");
        }
    }

    /**
     * Returns to the welcome screen.
     */
    private void returnToWelcome() {
        new WelcomeFrame().setVisible(true);
        dispose();
    }
}
