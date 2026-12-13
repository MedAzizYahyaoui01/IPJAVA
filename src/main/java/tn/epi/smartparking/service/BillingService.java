package tn.epi.smartparking.service;

import tn.epi.smartparking.model.PaymentMethod;
import tn.epi.smartparking.model.Tariff;

import java.time.LocalDateTime;

/**
 * M6 - Service for parking fees and payments.
 */
public interface BillingService {

    /**
     * Computes the fee of a stay (F6.1): each started hour is charged, peak hours cost more,
     * and each block of 24 hours costs at most the daily cap.
     */
    double computeFee(LocalDateTime entry, LocalDateTime exit);

    /**
     * Pays an amount (F6.2). A card is always accepted (the payment gateway is simulated).
     *
     * @return how it was paid, for the invoice, e.g. "cash, change 4.75 TND".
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
