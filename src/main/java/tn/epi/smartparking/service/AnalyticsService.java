package tn.epi.smartparking.service;

import tn.epi.smartparking.model.Snapshot;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * M7 - Service for occupancy statistics, revenue and the availability forecast.
 */
public interface AnalyticsService {

    /** Stores the current occupancy rate of the car park with its time (the scheduler does it every hour). */
    void recordSnapshot(LocalDateTime at);

    /** Adds a past measure to the history (used for the sample data). */
    void addHistory(Snapshot snapshot);

    /**
     * Share of the usable spots that are occupied or reserved, from 0.0 to 1.0 (F7.1).
     * OUT_OF_SERVICE spots are not usable, so they do not count.
     */
    double occupancyRate();

    /** The same rate for each zone, e.g. "L1-A" -> 0.4, in the order of the live map (F7.1). */
    Map<String, Double> occupancyByZone();

    /** Forecast occupancy at an hour = average of the past snapshots taken at that hour (F7.3). */
    OptionalDouble forecast(int hour);

    /** Suggested peak multiplier for an hour: x1.5 from 80 % forecast, x1.2 from 60 %, else x1.0 (F7.4). */
    double suggestedMultiplier(int hour);

    /**
     * Fees of the stays that ended between two days, both included (F7.2).
     *
     * @throws IllegalArgumentException if from is after to.
     */
    double revenueBetween(LocalDate from, LocalDate to);

    /** Fees of all the stays that ended since the start (F7.2). */
    double totalRevenue();
}
