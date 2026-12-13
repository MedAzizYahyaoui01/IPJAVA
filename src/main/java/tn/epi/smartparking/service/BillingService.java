package tn.epi.smartparking.service;

import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Tariff;

import java.time.LocalDateTime;

/**
 * M6 - Service for parking fees and payments.
 */
public interface BillingService {

    /** Computes the fee of a stay: each started hour is charged, peak hours cost more (F6.1). */
    double computeFee(LocalDateTime entry, LocalDateTime exit);

    /**
     * Pays an amount and returns the receipt line (F6.2, F6.3).
     *
     * @throws IllegalArgumentException if the cash given is not enough.
     */
    String pay(double amount, PaymentMethod method);

    /** Returns the total amount paid since the start (F7.2). */
    double totalRevenue();

    /** Returns the tariff in use (F2.3). */
    Tariff getTariff();

    /** Replaces the tariff; the next fees use the new one (F2.3). */
    void updateTariff(Tariff tariff);
}
