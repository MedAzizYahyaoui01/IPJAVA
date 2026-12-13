package tn.epi.smartparking.service;

import tn.epi.smartparking.model.PaymentMethod;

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
}
