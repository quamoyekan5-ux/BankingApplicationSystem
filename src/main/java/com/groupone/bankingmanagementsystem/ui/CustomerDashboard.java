package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.AuthService;
import com.groupone.bankingmanagementsystem.service.BankingService;
import com.groupone.bankingmanagementsystem.service.TransactionService;
import com.groupone.bankingmanagementsystem.service.TransferService;
import com.groupone.bankingmanagementsystem.service.dto.DashboardData;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.ui.dialogs.ChangePinDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.DepositDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.ProfileDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.ReceiptDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.TransactionHistoryDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.TransferDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.WithdrawalDialog;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Main customer screen with balance, operations and logout. */
public final class CustomerDashboard extends JFrame {

    private CustomerSession session;
    private final BankingService bankingService = new BankingService();
    private final TransferService transferService = new TransferService();
    private final TransactionService transactionService = new TransactionService();
    private final AuthService authService = new AuthService();

    private final JLabel nameLabel = new JLabel();
    private final JLabel accountLabel = new JLabel();
    private final JLabel typeLabel = new JLabel();
    private final JLabel statusLabel = new JLabel();
    private final JLabel balanceLabel = new JLabel();

    /**
     * Builds the dashboard and loads current data.
     *
     * @param session authenticated customer session
     */
    public CustomerDashboard(CustomerSession session) {
        super("OLY BANK - Customer Dashboard");
        this.session = session;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);
        add(UiTheme.header("Customer Dashboard", "Welcome back to OLY BANK"), BorderLayout.NORTH);

        JPanel info = new JPanel(new GridLayout(3, 2, 14, 8));
        info.setBackground(UiTheme.BACKGROUND);
        info.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        nameLabel.setFont(UiTheme.BOLD_FONT);
        balanceLabel.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        balanceLabel.setForeground(UiTheme.GREEN);
        info.add(labelWithCaption("Customer", nameLabel));
        info.add(labelWithCaption("Account number", accountLabel));
        info.add(labelWithCaption("Account type", typeLabel));
        info.add(labelWithCaption("Status", statusLabel));
        info.add(labelWithCaption("Available balance", balanceLabel));
        add(info, BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(4, 2, 14, 12));
        actions.setBackground(UiTheme.BACKGROUND);
        actions.setBorder(BorderFactory.createEmptyBorder(10, 60, 10, 60));

        JButton balanceButton = UiTheme.button("Check Balance");
        JButton depositButton = UiTheme.button("Deposit");
        JButton withdrawButton = UiTheme.button("Withdraw");
        JButton transferButton = UiTheme.button("Transfer");
        JButton historyButton = UiTheme.button("Transaction History");
        JButton profileButton = UiTheme.button("Account Profile");
        JButton pinButton = UiTheme.button("Change PIN");
        JButton logoutButton = UiTheme.button("Logout");

        balanceButton.addActionListener(event -> checkBalance());
        depositButton.addActionListener(event -> {
            DepositDialog.show(this, bankingService, session);
            loadDashboard();
        });
        withdrawButton.addActionListener(event -> {
            WithdrawalDialog.show(this, bankingService, session);
            loadDashboard();
        });
        transferButton.addActionListener(event -> {
            TransferDialog.show(this, transferService, session);
            loadDashboard();
        });
        historyButton.addActionListener(event -> TransactionHistoryDialog.show(this, transactionService, session));
        profileButton.addActionListener(event -> {
            ProfileDialog.show(this, bankingService, session);
            loadDashboard();
        });
        pinButton.addActionListener(event -> ChangePinDialog.show(this, bankingService, session));
        logoutButton.addActionListener(event -> logout());

        actions.add(balanceButton);
        actions.add(depositButton);
        actions.add(withdrawButton);
        actions.add(transferButton);
        actions.add(historyButton);
        actions.add(profileButton);
        actions.add(pinButton);
        actions.add(logoutButton);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footer.setBackground(UiTheme.BACKGROUND);
        footer.add(new JLabel("All deposits and transfers are simulated."));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(UiTheme.BACKGROUND);
        bottom.add(actions, BorderLayout.CENTER);
        bottom.add(footer, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(760, 700));
        UiTheme.center(this);
        loadDashboard();
    }

    /**
     * Wraps a value label with a small caption.
     *
     * @param caption caption text
     * @param value value label
     * @return panel containing both labels
     */
    private JPanel labelWithCaption(String caption, JLabel value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BACKGROUND);
        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(UiTheme.NORMAL_FONT);
        captionLabel.setForeground(new java.awt.Color(90, 105, 125));
        panel.add(captionLabel, BorderLayout.NORTH);
        panel.add(value, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Reloads dashboard values from the database and refreshes the in-memory session.
     */
    private void loadDashboard() {
        try {
            DashboardData data = bankingService.getDashboard(session);
            this.session = new CustomerSession(data.getCustomer(), data.getAccount(), session.getLoginAt());
            nameLabel.setText(data.getCustomer().getFullName());
            accountLabel.setText(data.getAccount().getAccountNumber());
            typeLabel.setText(data.getAccount().getType().displayName());
            statusLabel.setText(data.getAccount().getStatus().name());
            statusLabel.setForeground(data.getAccount().isActive() ? UiTheme.GREEN : UiTheme.RED);
            balanceLabel.setText(UiTheme.money(data.getAccount().getBalance()));
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }

    /**
     * Shows the current balance in a dialog.
     */
    private void checkBalance() {
        loadDashboard();
        UiTheme.showInfo(this, "Available balance: " + balanceLabel.getText());
    }

    /**
     * Logs out and returns to the welcome screen.
     */
    private void logout() {
        authService.logout();
        new WelcomeFrame().setVisible(true);
        dispose();
    }
}
