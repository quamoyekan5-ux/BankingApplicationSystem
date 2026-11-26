package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.model.AdminSession;
import com.groupone.bankingmanagementsystem.service.AdminService;
import com.groupone.bankingmanagementsystem.service.dto.CustomerSummary;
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

/** Admin dialog for updating a selected customer's permitted profile fields. */
public final class AdminCustomerEditDialog extends JDialog {

    private final JTextField phone = new JTextField(18);
    private final JTextField email = new JTextField(18);
    private final JTextField address = new JTextField(18);
    private final JTextField occupation = new JTextField(18);
    private final AdminService service;
    private final AdminSession session;
    private final CustomerSummary selected;

    /**
     * Creates the dialog.
     *
     * @param parent owning component
     * @param service admin service
     * @param session active admin session
     * @param selected customer row to edit
     */
    private AdminCustomerEditDialog(java.awt.Component parent, AdminService service,
                                    AdminSession session, CustomerSummary selected) {
        super(JOptionPane.getFrameForComponent(parent), "Edit Customer", true);
        this.service = service;
        this.session = session;
        this.selected = selected;
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);

        phone.setText(selected.getPhone());
        email.setText(selected.getEmail());

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(22, 32, 12, 32));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(7, 8, 7, 8);
        UiTheme.addFormRow(form, constraints, 0, "Customer", new JLabel(selected.getName()));
        UiTheme.addFormRow(form, constraints, 1, "Account number", new JLabel(selected.getAccountNumber()));
        UiTheme.addFormRow(form, constraints, 2, "Phone *", phone);
        UiTheme.addFormRow(form, constraints, 3, "Email *", email);
        UiTheme.addFormRow(form, constraints, 4, "Address *", address);
        UiTheme.addFormRow(form, constraints, 5, "Occupation", occupation);
        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton save = UiTheme.button("Save Changes");
        JButton cancel = UiTheme.button("Cancel");
        save.addActionListener(event -> save());
        cancel.addActionListener(event -> dispose());
        buttons.add(save);
        buttons.add(cancel);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(560, 420));
        UiTheme.center(this);
    }

    /**
     * Opens the dialog.
     *
     * @param parent owning component
     * @param service admin service
     * @param session active admin session
     * @param selected selected customer row
     */
    public static void show(java.awt.Component parent, AdminService service,
                            AdminSession session, CustomerSummary selected) {
        new AdminCustomerEditDialog(parent, service, session, selected).setVisible(true);
    }

    /**
     * Saves the selected customer's profile.
     */
    private void save() {
        try {
            service.updateCustomerProfile(session, selected.getAccountNumber(), phone.getText(),
                    email.getText(), address.getText(), occupation.getText());
            UiTheme.showInfo(this, "Customer profile updated successfully.");
            dispose();
        } catch (BankingException exception) {
            ReceiptDialog.error(this, exception.getMessage());
        }
    }
}
