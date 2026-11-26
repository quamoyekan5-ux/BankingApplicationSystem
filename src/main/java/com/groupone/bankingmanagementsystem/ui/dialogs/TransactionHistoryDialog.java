package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.model.Transaction;
import com.groupone.bankingmanagementsystem.service.TransactionService;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.ui.UiTheme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Shows a customer's ledger entries, newest first. */
public final class TransactionHistoryDialog extends JDialog {

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"Reference", "Type", "Amount", "Balance After", "Date", "Details"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    /**
     * Creates and loads the dialog.
     *
     * @param parent owning component
     * @param service transaction service
     * @param session active customer session
     */
    private TransactionHistoryDialog(java.awt.Component parent, TransactionService service,
                                     CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Transaction History", true);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        try {
            for (Transaction transaction : service.getCustomerHistory(session)) {
                String details = transaction.getRelatedAccountNumber() == null
                        ? transaction.getDescription()
                        : transaction.getDescription() + " (" + transaction.getRelatedAccountNumber() + ")";
                tableModel.addRow(new Object[]{
                        transaction.getReference(),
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

        JTable table = new JTable(tableModel);
        table.setFont(UiTheme.NORMAL_FONT);
        table.setRowHeight(26);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton close = UiTheme.button("Close");
        close.addActionListener(event -> dispose());
        buttons.add(close);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(900, 480));
        UiTheme.center(this);
    }

    /**
     * Opens the dialog.
     *
     * @param parent owning component
     * @param service transaction service
     * @param session active session
     */
    public static void show(java.awt.Component parent, TransactionService service, CustomerSession session) {
        new TransactionHistoryDialog(parent, service, session).setVisible(true);
    }
}
