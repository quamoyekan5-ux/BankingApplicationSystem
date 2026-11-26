/*
 * Group 1 - Object-Oriented Programming using Java
 * OLY BANK - Banking Management System
 */

package com.groupone.bankingmanagementsystem;

import com.groupone.bankingmanagementsystem.ui.WelcomeFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application entry point.
 *
 * <p>The main method only starts the Swing event-dispatch thread and opens the first screen. All
 * business behaviour lives in the model, dao, service and ui packages.</p>
 *
 * @author Group 1
 */
public final class BankingManagementSystem {

    /** Utility class: no instances are needed. */
    private BankingManagementSystem() {
    }

    /**
     * Starts the OLY BANK desktop application.
     *
     * @param args command-line arguments (not used by the MVP)
     */
    public static void main(String[] args) {
        // Nimbus gives the Swing screens a cleaner modern look than the default metal theme.
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception exception) {
            // Swing still works with its default look and feel if Nimbus is unavailable.
            System.err.println("Nimbus look and feel unavailable; using the default theme.");
        }

        SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
    }
}
