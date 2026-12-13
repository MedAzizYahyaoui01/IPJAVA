package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.PaymentMethod.Card;
import tn.epi.smartparking.model.PaymentMethod.Cash;
import tn.epi.smartparking.model.PaymentMethod.Wallet;
import tn.epi.smartparking.model.Tariff;
import tn.epi.smartparking.service.BillingService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * Default implementation of {@link BillingService}.
 */
public class BillingServiceImpl implements BillingService {

    /** Peak windows: 08:00-10:00 and 17:00-19:00. */
    private static final LocalTime[][] PEAKS = {
            {LocalTime.of(8, 0), LocalTime.of(10, 0)},
            {LocalTime.of(17, 0), LocalTime.of(19, 0)}
    };

    private Tariff tariff;
    private double revenue;

    public BillingServiceImpl(Tariff tariff) {
        this.tariff = tariff;
    }

    @Override
    public double computeFee(LocalDateTime entry, LocalDateTime exit) {
        long minutes = Duration.between(entry, exit).toMinutes();
        if (minutes < tariff.freeMinutes()) {
            return 0.0;
        }
        long hours = (minutes + 59) / 60;                   // started hours
        double fee = 0;
        for (int h = 0; h < hours; h++) {
            LocalTime hourStart = entry.plusHours(h).toLocalTime();
            fee += tariff.hourlyRate() * (isPeak(hourStart) ? tariff.peakMultiplier() : 1.0);
        }
        long days = hours / 24;
        double cap = tariff.dailyCap() * (days + 1);
        return round(Math.min(fee, cap));
    }

    @Override
    public String pay(double amount, PaymentMethod method) {
        // Pattern matching on the sealed PaymentMethod
        String detail = switch (method) {
            case Card(String last4) -> "card ****" + last4;
            case Cash(double given) when given < amount ->
                    throw new IllegalArgumentException("Not enough cash: " + given + " < " + amount);
            case Cash(double given) -> "cash, change " + round(given - amount) + " TND";
            case Wallet(String email) -> "wallet of " + email;
        };
        revenue += amount;
        return "Paid %.2f TND by %s".formatted(amount, detail);       // F6.3 invoice line
    }

    @Override
    public double totalRevenue() {
        return round(revenue);
    }

    @Override
    public Tariff getTariff() {
        return tariff;
    }

    @Override
    public void updateTariff(Tariff tariff) {
        if (tariff == null) {
            throw new IllegalArgumentException("Tariff is required");
        }
        this.tariff = tariff;
    }

    static boolean isPeak(LocalTime t) {
        for (LocalTime[] p : PEAKS) {
            if (!t.isBefore(p[0]) && t.isBefore(p[1])) return true;
        }
        return false;
    }

    private static double round(double v) {
        return Math.round(v * 100) / 100.0;
    }
}
