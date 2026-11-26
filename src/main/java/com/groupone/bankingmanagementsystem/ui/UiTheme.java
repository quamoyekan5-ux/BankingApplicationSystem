package com.groupone.bankingmanagementsystem.ui;

import com.groupone.bankingmanagementsystem.util.MoneyFormatter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.Window;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/** Shared Swing look-and-feel helpers so the screens stay visually consistent. */
public final class UiTheme {

    /** Deep navy used in headers. */
    public static final Color NAVY = new Color(18, 37, 67);

    /** Accent blue used for primary buttons. */
    public static final Color BLUE = new Color(32, 91, 160);

    /** Pale background used by content panels. */
    public static final Color BACKGROUND = new Color(244, 247, 251);

    /** Green used for success/status text. */
    public static final Color GREEN = new Color(27, 132, 79);

    /** Red used for error/status text. */
    public static final Color RED = new Color(178, 45, 45);

    /** Large title font. */
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 27);

    /** Normal label font. */
    public static final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    /** Bold label font. */
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14);

    /** Date/time display pattern. */
    private static final DateTimeFormatter DATE_TIME =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    /** Utility class: no instances are needed. */
    private UiTheme() {
    }

    /**
     * Creates a consistently styled button.
     *
     * @param text button label
     * @return styled button
     */
    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setFont(BOLD_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setPreferredSize(new Dimension(190, 42));
        button.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Creates a dark header with a title and subtitle.
     *
     * @param title main heading
     * @param subtitle supporting text
     * @return header panel
     */
    public static JPanel header(String title, String subtitle) {
        JPanel panel = new JPanel(new java.awt.BorderLayout());
        panel.setBackground(NAVY);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(subtitle);
        subtitleLabel.setFont(NORMAL_FONT);
        subtitleLabel.setForeground(new Color(199, 214, 235));

        panel.add(titleLabel, java.awt.BorderLayout.NORTH);
        panel.add(subtitleLabel, java.awt.BorderLayout.SOUTH);
        return panel;
    }

    /**
     * Adds a labelled field to a GridBagLayout form.
     *
     * @param panel form panel
     * @param constraints shared constraints object
     * @param row zero-based row index
     * @param labelText field label
     * @param field input component
     */
    public static void addFormRow(JPanel panel, GridBagConstraints constraints, int row,
                                  String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(BOLD_FONT);
        label.setHorizontalAlignment(JLabel.RIGHT);

        constraints.gridx = 0;
        constraints.gridy = row;
        constraints.weightx = 0;
        constraints.fill = GridBagConstraints.NONE;
        constraints.anchor = GridBagConstraints.LINE_END;
        panel.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.LINE_START;
        panel.add(field, constraints);
    }

    /**
     * Shows a user-safe error dialog.
     *
     * @param parent owning component
     * @param message message from a service exception
     */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "OLY BANK - Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows an informational dialog.
     *
     * @param parent owning component
     * @param message message to display
     */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "OLY BANK", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Formats an amount using the shared Naira formatter.
     *
     * @param amount amount to display
     * @return formatted amount
     */
    public static String money(BigDecimal amount) {
        return MoneyFormatter.format(amount);
    }

    /**
     * Formats a date/time for tables and receipts.
     *
     * @param dateTime value to format
     * @return formatted date/time, or an empty string
     */
    public static String dateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATE_TIME);
    }

    /**
     * Centres a window on the screen.
     *
     * @param window window to centre
     */
    public static void center(Window window) {
        Dimension screen = GraphicsEnvironment.getLocalGraphicsEnvironment()
                .getDefaultScreenDevice().getDefaultConfiguration().getBounds().getSize();
        window.setLocation((screen.width - window.getWidth()) / 2,
                (screen.height - window.getHeight()) / 2);
    }
}
