package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.model.AccountType;
import com.groupone.bankingmanagementsystem.service.RegistrationService;
import com.groupone.bankingmanagementsystem.service.dto.RegistrationRequest;
import com.groupone.bankingmanagementsystem.service.exception.BankingException;
import com.groupone.bankingmanagementsystem.util.InputValidator;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/** Registration screen that collects customer details and shows the generated account number. */
public final class RegisterFrame extends JFrame {

    private final JTextField firstName = new JTextField(18);
    private final JTextField lastName = new JTextField(18);
    private final JTextField phone = new JTextField(18);
    private final JTextField email = new JTextField(18);
    private final JTextField address = new JTextField(18);
    private final JTextField dateOfBirth = new JTextField(18);
    private final JComboBox<String> gender = new JComboBox<>(new String[]{"", "Female", "Male", "Other"});
    private final JTextField occupation = new JTextField(18);
    private final JComboBox<String> accountType = new JComboBox<>(
            new String[]{AccountType.SAVINGS.displayName(), AccountType.CURRENT.displayName()});
    private final JPasswordField pin = new JPasswordField(18);
    private final JPasswordField confirmPin = new JPasswordField(18);
    private final RegistrationService registrationService = new RegistrationService();

    /**
     * Builds the registration form.
     */
    public RegisterFrame() {
        super("OLY BANK - Create Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.BACKGROUND);
        add(UiTheme.header("Create Account", "Fields marked * are required"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.BACKGROUND);
        form.setBorder(BorderFactory.createEmptyBorder(18, 24, 12, 24));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(7, 8, 7, 8);

        UiTheme.addFormRow(form, constraints, 0, "First name *", firstName);
        UiTheme.addFormRow(form, constraints, 1, "Last name *", lastName);
        UiTheme.addFormRow(form, constraints, 2, "Phone *", phone);
        UiTheme.addFormRow(form, constraints, 3, "Email *", email);
        UiTheme.addFormRow(form, constraints, 4, "Address *", address);
        UiTheme.addFormRow(form, constraints, 5, "Date of birth", dateOfBirth);
       UiTheme.addFormRow(form, constraints, 6, "Format: yyyy-MM-dd", new JLabel(""));
        UiTheme.addFormRow(form, constraints, 7, "Gender", gender);
        UiTheme.addFormRow(form, constraints, 8, "Occupation", occupation);
        UiTheme.addFormRow(form, constraints, 9, "Account type *", accountType);
        UiTheme.addFormRow(form, constraints, 10, "4-digit PIN *", pin);
        UiTheme.addFormRow(form, constraints, 11, "Confirm PIN *", confirmPin);

        add(form, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 12));
        buttons.setBackground(UiTheme.BACKGROUND);
        JButton submit = UiTheme.button("Create Account");
        JButton clear = UiTheme.button("Clear");
        JButton back = UiTheme.button("Back");
        submit.addActionListener(event -> register());
        clear.addActionListener(event -> clearForm());
        back.addActionListener(event -> returnToWelcome());
        buttons.add(submit);
        buttons.add(clear);
        buttons.add(back);
        add(buttons, BorderLayout.SOUTH);

        pack();
        setSize(new Dimension(620, 640));
        UiTheme.center(this);
    }

    /**
     * Reads the form, validates input through the service and displays the new account number.
     */
    private void register() {
        final LocalDate birthDate;
        try {
            birthDate = InputValidator.optionalDate(dateOfBirth.getText());
        } catch (IllegalArgumentException exception) {
            UiTheme.showError(this, exception.getMessage());
            return;
        }

        RegistrationRequest request = new RegistrationRequest(
                firstName.getText(),
                lastName.getText(),
                phone.getText(),
                email.getText(),
                address.getText(),
                birthDate,
                (String) gender.getSelectedItem(),
                occupation.getText(),
                AccountType.values()[accountType.getSelectedIndex()],
                new String(pin.getPassword()),
                new String(confirmPin.getPassword()));

        try {
            String generatedNumber = registrationService.register(request);
            UiTheme.showInfo(this, "Account created successfully!\n\n"
                    + "Account number: " + generatedNumber
                    + "\nAccount type: " + AccountType.values()[accountType.getSelectedIndex()].displayName()
                    + "\n\nKeep your account number and PIN private.\n"
                    + "This is a simulation; no real money is involved.");
            returnToWelcome();
        } catch (BankingException exception) {
            UiTheme.showError(this, exception.getMessage());
        }
    }

    /**
     * Clears every input field.
     */
    private void clearForm() {
        firstName.setText("");
        lastName.setText("");
        phone.setText("");
        email.setText("");
        address.setText("");
        dateOfBirth.setText("");
        gender.setSelectedIndex(0);
        occupation.setText("");
        accountType.setSelectedIndex(0);
        pin.setText("");
        confirmPin.setText("");
    }

    /**
     * Closes this screen and returns to the welcome screen.
     */
    private void returnToWelcome() {
        new WelcomeFrame().setVisible(true);
        dispose();
    }
}
