package tn.epi.smartparking.model;

import java.util.Locale;

/**
 * Amounts in Tunisian dinars. Every amount is printed through {@link #format}, so it looks the same
 * on every computer (audit bug 7: a French Windows printed "5,25" next to "4.75").
 */
public class Money {

    /** "5.25 TND": always a dot and 2 decimals. Locale.ROOT = no language rules. */
    public static String format(double amount) {
        return String.format(Locale.ROOT, "%.2f TND", amount);
    }

    /** Rounds to the millime: 2 decimals. */
    public static double round(double amount) {
        return Math.round(amount * 100) / 100.0;
    }
}
