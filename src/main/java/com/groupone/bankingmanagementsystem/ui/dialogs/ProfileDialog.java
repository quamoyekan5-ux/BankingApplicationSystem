package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.Customer;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Displays the customer profile and allows only approved fields to be edited. */
public final class ProfileDialog extends JDialog {

    private final JTextField phone = new JTextField(18);
    private final JTextField email = new JTextField(18);
    private final JTextField address = new JTextField(18);
    private final JTextField occupation = new JTextField(18);
    private final BankingService service;
    private final CustomerSession session;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service banking service
     * @param session active customer session
     */
    private ProfileDialog(java.awt.Component parent, BankingService service, CustomerSession session) {
        super(JOptionPane.getFrameForComponent(parent), "Account Profile", true);
        this.service = service;
        this.session = session;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        Customer customer = session.getCustomer();
        phone.setText(customer.getPhone());
        email.setText(customer.getEmail());
        address.setText(customer.getAddress());
        occupation.setText(customer.getOccupation() == null ? "" : customer.getOccupation());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(22, 32, 12, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(7, 8, 7, 8);

        UiTheme.addFormRow(form, constraints, 0, "Full name",
                new JLabel(customer.getFullName()));
        UiTheme.addFormRow(form, constraints, 1, "Account number",
                new JLabel(session.getAccountNumber()));
        UiTheme.addFormRow(form, constraints, 2, "Account type",
                new JLabel(session.getAccount().getType().displayName()));
        UiTheme.addFormRow(form, constraints, 3, "Balance",
                new JLabel(UiTheme.money(session.getAccount().getBalance())));
        UiTheme.addFormRow(form, constraints, 4, "Phone *", phone);
        UiTheme.addFormRow(form, constraints, 5, "Email *", email);
        UiTheme.addFormRow(form, constraints, 6, "Address *", address);
        UiTheme.addFormRow(form, constraints, 7, "Occupation", occupation);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton save = UiTheme.button("Save Changes");
        JButton close = UiTheme.button("Close");
        save.addActionListener(event -> save());
        close.addActionListener(event -> dispose());
        buttons.add(save);
        buttons.add(close);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(560, 520));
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
        new ProfileDialog(parent, service, session).setVisible(true);
    }

    /**
     * Saves the editable fields.
     */
    private void save() {
        try {
            service.updateProfile(session, phone.getText(), email.getText(),
                    address.getText(), occupation.getText());
            UiTheme.showInfo(this, "Profile updated successfully.");
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }
}
