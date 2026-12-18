package edu.retech.util;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class CurrencyFormatter {

    private static final NumberFormat FORMATTER = NumberFormat.getNumberInstance(Locale.US);

    static {
        FORMATTER.setMinimumFractionDigits(2);
        FORMATTER.setMaximumFractionDigits(2);
    }

    public static String format(BigDecimal amount) {
        if (amount == null) {
            return "Rs. 0.00";
        }

        return "Rs. " + FORMATTER.format(amount);
    }
}
