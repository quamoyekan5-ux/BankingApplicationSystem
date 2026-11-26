package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.model.AccountStatus;
import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.service.AdminService;
import com.groupone.bankingmanagementsystem.service.AuthService;
import com.groupone.bankingmanagementsystem.service.TransactionService;
import com.groupone.bankingmanagementsystem.service.dto.CustomerSummary;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.ui.dialogs.AdminCustomerEditDialog;
import com.groupone.bankingmanagementsystem.ui.dialogs.ReceiptDialog;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Administrator screen for customer review, status control and transaction monitoring. */
public final class AdminDashboard extends JFrame {

    private final AdminSession session;
    private final AdminService adminService = new AdminService();
    private final TransactionService transactionService = new TransactionService();
    private final AuthService authService = new AuthService();

    private final JTextField searchField = new JTextField(20);
    private JTable customerTable;
    private List<CustomerSummary> visibleCustomers = new ArrayList<>();
    private final DefaultTableModel customerModel = readOnlyModel(
            new String[]{"Name", "Account", "Type", "Balance", "Status", "Email", "Phone"});
    private final DefaultTableModel transactionModel = readOnlyModel(
            new String[]{"Reference", "Account", "Type", "Amount", "Balance After", "Date", "Details"});

    /**
     * Builds the admin dashboard.
     *
     * @param session authenticated admin session
     */
    public AdminDashboard(AdminSession session) {
        super("OLY BANK - Admin Dashboard");
        this.session = session;
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);
        add(UiTheme.header("Admin Dashboard", "Signed in as " + session.getUsername()), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.NORMAL_FONT);
        tabs.addTab("Customers", buildCustomerPanel());
        tabs.addTab("Transactions", buildTransactionPanel());
        add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setBackground(UiTheme.BACKGROUND);
        JButton logout = UiTheme.button("Logout");
        logout.addActionListener(event -> logout());
        footer.add(logout);
        add(footer, BorderLayout.SOUTH);

        setSize(new Dimension(1050, 680));
        UiTheme.center(this);
        loadCustomers();
        loadTransactions();
    }

    /**
     * Builds the customer tab with search, table and management buttons.
     *
     * @return customer panel
     */
    private JPanel buildCustomerPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BACKGROUND);

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        search.setBackground(UiTheme.BACKGROUND);
        search.setBorder(BorderFactory.createEmptyBorder(8, 12, 4, 12));
        search.add(new JLabel("Search:"));
        search.add(searchField);
        JButton searchButton = UiTheme.button("Search");
        JButton refreshButton = UiTheme.button("Refresh");
        searchButton.addActionListener(event -> loadCustomers());
        refreshButton.addActionListener(event -> {
            searchField.setText("");
            loadCustomers();
        });
        search.add(searchButton);
        search.add(refreshButton);
        panel.add(search, BorderLayout.NORTH);

        customerTable = new JTable(customerModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        customerTable.setFont(UiTheme.NORMAL_FONT);
        customerTable.setRowHeight(26);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(1, 3, 12, 12));
        actions.setBackground(UiTheme.BACKGROUND);
        actions.setBorder(BorderFactory.createEmptyBorder(8, 60, 12, 60));
        JButton disable = UiTheme.button("Disable Account");
        JButton enable = UiTheme.button("Enable Account");
        JButton edit = UiTheme.button("Edit Customer");
        disable.addActionListener(event -> changeStatus(AccountStatus.DISABLED));
        enable.addActionListener(event -> changeStatus(AccountStatus.ACTIVE));
        edit.addActionListener(event -> editSelected());
        actions.add(disable);
        actions.add(enable);
        actions.add(edit);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Builds the read-only transactions tab.
     *
     * @return transaction panel
     */
    private JPanel buildTransactionPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiTheme.BACKGROUND);

        JTable table = new JTable(transactionModel);
        table.setFont(UiTheme.NORMAL_FONT);
        table.setRowHeight(26);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        actions.setBackground(UiTheme.BACKGROUND);
        JButton refresh = UiTheme.button("Refresh Transactions");
        refresh.addActionListener(event -> loadTransactions());
        actions.add(refresh);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Loads customer rows from the service.
     */
    private void loadCustomers() {
        try {
            visibleCustomers = searchField.getText().isBlank()
                    ? adminService.listCustomers(session)
                    : adminService.searchCustomers(session, searchField.getText());
            customerModel.setRowCount(0);
            for (CustomerSummary row : visibleCustomers) {
                customerModel.addRow(new Object[]{
                        row.getName(),
                        row.getAccountNumber(),
                        row.getAccountType().displayName(),
                        UiTheme.money(row.getBalance()),
                        row.getStatus().name(),
                        row.getEmail(),
                        row.getPhone()
                });
            }
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }

    /**
     * Loads system-wide transaction rows from the service.
     */
    private void loadTransactions() {
        try {
            transactionModel.setRowCount(0);
            for (Transaction transaction : transactionService.getAllTransactions(session, 200)) {
                String details = transaction.getRelatedAccountNumber() == null
                        ? transaction.getDescription()
                        : transaction.getDescription() + " (" + transaction.getRelatedAccountNumber() + ")";
                transactionModel.addRow(new Object[]{
                        transaction.getReference(),
                        "Account #" + transaction.getAccountId(),
                        transaction.getType().name().replace('_', ' '),
                        UiTheme.money(transaction.getAmount()),
                        UiTheme.money(transaction.getBalanceAfter()),
                        UiTheme.dateTime(transaction.getCreatedAt()),
                        details == null ? "" : details
                });
            }
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }

    /**
     * Changes the status of the selected customer account.
     *
     * @param status new status
     */
    private void changeStatus(AccountStatus status) {
        CustomerSummary selected = selectedCustomer();
        if (selected == null) {
            return;
        }
        try {
            adminService.setAccountStatus(session, selected.getAccountNumber(), status);
            UiTheme.showInfo(this, selected.getAccountNumber() + " is now " + status.name() + ".");
            loadCustomers();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }

    /**
     * Opens the edit dialog for the selected customer.
     */
    private void editSelected() {
        CustomerSummary selected = selectedCustomer();
        if (selected == null) {
            return;
        }
        AdminCustomerEditDialog.show(this, adminService, session, selected);
        loadCustomers();
    }

    /**
     * @return selected customer summary, or {@code null} with a message if none is selected
     */
    private CustomerSummary selectedCustomer() {
        int row = customerTable.getSelectedRow();
        if (row < 0) {
            UiTheme.showError(this, "Select a customer row first.");
            return null;
        }
        int modelRow = customerTable.convertRowIndexToModel(row);
        if (modelRow < 0 || modelRow >= visibleCustomers.size()) {
            UiTheme.showError(this, "Select a customer row first.");
            return null;
        }
        return visibleCustomers.get(modelRow);
    }

    /**
     * Creates a table model whose cells cannot be edited directly.
     *
     * @param columns column headings
     * @return read-only model
     */
    private DefaultTableModel readOnlyModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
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
