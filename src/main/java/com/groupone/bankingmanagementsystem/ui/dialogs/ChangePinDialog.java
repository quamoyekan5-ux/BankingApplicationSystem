package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.CustomerSession;
import com.groupone.bankingmanagementsystem.service.BankingService;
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

/** Modal form for changing a customer PIN. */
public final class ChangePinDialog extends JDialog {

    private final JPasswordField current = new JPasswordField(16);
    private final JPasswordField replacement = new JPasswordField(16);
    private final JPasswordField confirmation = new JPasswordField(16);
    private final BankingService service;
    private final CustomerSession session;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service banking service
     * @param session active customer session
     */
    private ChangePinDialog(java.awt.Component parent, BankingService service, CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Change PIN", true);
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(24, 32, 16, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(8, 8, 8, 8);
        UiTheme.addFormRow(form, constraints, 0, "Current PIN", current);
        UiTheme.addFormRow(form, constraints, 1, "New PIN", replacement);
        UiTheme.addFormRow(form, constraints, 2, "Confirm new PIN", confirmation);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton submit = UiTheme.button("Change PIN");
        JButton cancel = UiTheme.button("Cancel");
        submit.addActionListener(event -> changePin());
        cancel.addActionListener(event -> dispose());
        buttons.add(submit);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(480, 300));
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
        new ChangePinDialog(parent, service, session).setVisible(true);
    }

    /**
     * Calls the service after collecting the three PIN entries.
     */
    private void changePin() {
        try {
            service.changePin(session,
                    new String(current.getPassword()),
                    new String(replacement.getPassword()),
                    new String(confirmation.getPassword()));
            UiTheme.showInfo(this, "PIN changed successfully.");
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
            current.setText("");
            replacement.setText("");
            confirmation.setText("");
        }
    }
}
