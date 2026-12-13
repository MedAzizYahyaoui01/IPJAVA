package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.Money;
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
        double total = 0;
        double feeOfThisDay = 0;
        for (int h = 0; h < hours; h++) {
            LocalTime hourStart = entry.plusHours(h).toLocalTime();
            feeOfThisDay += tariff.hourlyRate() * (isPeak(hourStart) ? tariff.peakMultiplier() : 1.0);
            if ((h + 1) % 24 == 0) {                        // a full block of 24 hours is over
                total += Math.min(feeOfThisDay, tariff.dailyCap());
                feeOfThisDay = 0;
            }
        }
        total += Math.min(feeOfThisDay, tariff.dailyCap()); // the last, started block
        return Money.round(total);
    }

    @Override
    public String pay(double amount, PaymentMethod method) {
        // Pattern matching on the sealed PaymentMethod
        String paidBy = switch (method) {
            case Card(String last4) -> "card ****" + last4;
            case Cash(double given) when given < amount -> throw new IllegalArgumentException(
                    "Not enough cash: " + Money.format(given) + " given, " + Money.format(amount) + " to pay");
            case Cash(double given) -> "cash, change " + Money.format(given - amount);
            case Wallet(String email) -> "SmartPark wallet of " + email;
        };
        revenue += amount;
        return paidBy;
    }

    @Override
    public double totalRevenue() {
        return Money.round(revenue);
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
}
