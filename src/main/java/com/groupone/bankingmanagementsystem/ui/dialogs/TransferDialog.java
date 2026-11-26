package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.TransferService;
import com.groupone.bankingmanagementsystem.service.dto.TransferResult;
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

/** Modal form for internal transfers between OLY BANK accounts. */
public final class TransferDialog extends JDialog {

    private final JTextField recipient = new JTextField(16);
    private final JTextField amount = new JTextField(16);
    private final JPasswordField pin = new JPasswordField(16);
    private final TransferService service;
    private final CustomerSession session;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service transfer service
     * @param session active sender session
     */
    private TransferDialog(java.awt.Component parent, TransferService service, CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Transfer Money", true);
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 8, 8, 8);
        UiTheme.addFormRow(form, constraints, 0, "Recipient account", recipient);
        UiTheme.addFormRow(form, constraints, 1, "Amount (₦)", amount);
        UiTheme.addFormRow(form, constraints, 2, "Your PIN", pin);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton submit = UiTheme.button("Transfer");
        JButton cancel = UiTheme.button("Cancel");
        submit.addActionListener(event -> transfer());
        cancel.addActionListener(event -> dispose());
        buttons.add(submit);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(520, 320));
        UiTheme.center(this);
    }

    /**
     * Opens the dialog.
     *
     * @param parent owning component
     * @param service transfer service
     * @param session active sender session
     */
    public static void show(java.awt.Component parent, TransferService service, CustomerSession session) {
        new TransferDialog(parent, service, session).setVisible(true);
    }

    /**
     * Calls the transfer service and shows all references on success.
     */
    private void transfer() {
        try {
            TransferResult result = service.transfer(session, recipient.getText(),
                    amount.getText(), new String(pin.getPassword()));
            ReceiptDialog.show(this, "Transfer successful",
                    "Transfer reference: " + result.getTransferReference()
                    + "\nRecipient: " + result.getRecipientAccountNumber()
                    + "\nAmount: " + UiTheme.money(result.getAmount())
                    + "\nYour new balance: " + UiTheme.money(result.getSenderBalanceAfter())
                    + "\n\nDebit reference: " + result.getDebitReference()
                    + "\nCredit reference: " + result.getCreditReference());
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
            pin.setText("");
        }
    }
}
