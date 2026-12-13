package tn.epi.smartparking.model;

/**
 * M2/M6 - Pricing rules (F2.3), in Tunisian dinars (TND).
 * A record never changes: to change the tariff, the admin creates a new one.
 *
 * @param hourlyRate     price per started hour
 * @param dailyCap       the fee never goes above this for 24 h
 * @param peakMultiplier applied to hours that start in a peak window
 * @param freeMinutes    stays shorter than this are free
 */
public record Tariff(double hourlyRate, double dailyCap, double peakMultiplier, int freeMinutes) {

    public Tariff {
        if (hourlyRate <= 0) {
            throw new IllegalArgumentException("Hourly rate must be more than 0");
        }
        if (dailyCap < hourlyRate) {
            throw new IllegalArgumentException("Daily cap cannot be less than the hourly rate");
        }
        if (peakMultiplier < 1) {
            throw new IllegalArgumentException("Peak multiplier must be 1 or more");
        }
        if (freeMinutes < 0) {
            throw new IllegalArgumentException("Free minutes cannot be negative");
        }
    }

    public static Tariff standard() {
        return new Tariff(1.5, 15.0, 1.5, 15);
    }

    /** A copy with a new hourly rate and daily cap; the other rules stay the same. */
    public Tariff withPrices(double newHourlyRate, double newDailyCap) {
        return new Tariff(newHourlyRate, newDailyCap, peakMultiplier, freeMinutes);
    }
}
