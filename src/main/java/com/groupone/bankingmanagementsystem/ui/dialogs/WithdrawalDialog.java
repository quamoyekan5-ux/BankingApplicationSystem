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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Modal form for withdrawals that require a PIN confirmation. */
public final class WithdrawalDialog extends JDialog {

    private final JTextField amount = new JTextField(16);
    private final JPasswordField pin = new JPasswordField(16);
    private final BankingService service;
    private final CustomerSession session;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service banking service
     * @param session active customer session
     */
    private WithdrawalDialog(java.awt.Component parent, BankingService service, CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Withdraw Money", true);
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
        UiTheme.addFormRow(form, constraints, 1, "PIN", pin);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton submit = UiTheme.button("Withdraw");
        JButton cancel = UiTheme.button("Cancel");
        submit.addActionListener(event -> withdraw());
        cancel.addActionListener(event -> dispose());
        buttons.add(submit);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(480, 280));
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
        new WithdrawalDialog(parent, service, session).setVisible(true);
    }

    /**
     * Calls the service and shows the receipt on success.
     */
    private void withdraw() {
        try {
            Receipt receipt = service.withdraw(session, amount.getText(), new String(pin.getPassword()));
            ReceiptDialog.show(this, receipt.getTitle(),
                    "Reference: " + receipt.getReference()
                    + "\nAccount: " + receipt.getAccountNumber()
                    + "\nAmount: " + UiTheme.money(receipt.getAmount())
                    + "\nRemaining balance: " + UiTheme.money(receipt.getBalanceAfter())
                    + "\nTime: " + UiTheme.dateTime(receipt.getCompletedAt()));
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
            pin.setText("");
        }
    }
}
