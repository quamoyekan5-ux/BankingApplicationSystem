package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.BankingService;
import com.groupone.bankingmanagementsystem.service.dto.Receipt;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.ui.UiTheme;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Modal form for simulated deposits. */
public final class DepositDialog extends JDialog {

    private final JTextField amount = new JTextField(16);
    private final BankingService service;
    private final CustomerSession session;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service banking service
     * @param session active customer session
     */
    private DepositDialog(java.awt.Component parent, BankingService service, CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Deposit Money", true);
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 8, 8, 8);
        UiTheme.addFormRow(form, constraints, 0, "Amount (₦)", amount);
        UiTheme.addFormRow(form, constraints, 1, "", new JLabel("Example: 50000"));
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton submit = UiTheme.button("Deposit");
        JButton cancel = UiTheme.button("Cancel");
        submit.addActionListener(event -> deposit());
        cancel.addActionListener(event -> dispose());
        buttons.add(submit);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(480, 260));
        UiTheme.center(this);
    }

    /**
     * Opens the dialog.
     *
     * @param parent owning component
     * @param service banking service
     * @param session active session
     */
    public static void show(java.awt.Component parent, BankingService service, CustomerSession session) {
        new DepositDialog(parent, service, session).setVisible(true);
    }

    /**
     * Calls the service and shows the receipt on success.
     */
    private void deposit() {
        try {
            Receipt receipt = service.deposit(session, amount.getText(), "Simulated deposit");
            ReceiptDialog.show(this, receipt.getTitle(),
                    "Reference: " + receipt.getReference()
                    + "\nAccount: " + receipt.getAccountNumber()
                    + "\nAmount: " + UiTheme.money(receipt.getAmount())
                    + "\nNew balance: " + UiTheme.money(receipt.getBalanceAfter())
                    + "\nTime: " + UiTheme.dateTime(receipt.getCompletedAt()));
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }
}
