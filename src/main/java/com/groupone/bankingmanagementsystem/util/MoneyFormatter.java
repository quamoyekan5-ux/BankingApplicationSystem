package com.groupone.bankingmanagementsystem.util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Formats {@link BigDecimal} money values consistently as Naira amounts. */
public final class MoneyFormatter {

    /** Currency symbol used throughout the simulation. */
    public static final String NAIRA = "₦";

    /** Utility class: no instances are needed. */
    private MoneyFormatter() {
    }

    /**
     * Formats an amount with grouping and exactly two decimal places.
     *
     * @param amount amount to display
     * @return formatted value, for example {@code ₦125,500.00}
     */
    public static String format(BigDecimal amount) {
        if (amount == null) {
            return NAIRA + "0.00";
        }
        DecimalFormatSymbols symbols = new DecimalFormatSymbols();
        symbols.setCurrencySymbol(NAIRA);
        symbols.setGroupingSeparator(',');
        symbols.setDecimalSeparator('.');
        DecimalFormat formatter = new DecimalFormat("₦#,##0.00", symbols);
        return formatter.format(amount);
    }
}
