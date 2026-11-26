package com.groupone.bankingmanagementsystem.ui.dialogs;

import com.groupone.bankingmanagementsystem.ui.UiTheme;
import java.awt.Component;
import javax.swing.JOptionPane;

/** Small helper for displaying receipt-style confirmation messages. */
public final class ReceiptDialog {

    /** Utility class: no instances are needed. */
    private ReceiptDialog() {
    }

    /**
     * Displays a receipt message.
     *
     * @param parent owning component
     * @param title dialog title
     * @param message receipt body
     */
    public static void show(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a friendly error message from a service exception.
     *
     * @param parent owning component
     * @param message error text
     */
    public static void error(Component parent, String message) {
        UiTheme.showError(parent, message);
    }
}
