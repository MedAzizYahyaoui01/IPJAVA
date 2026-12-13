package tn.epi.smartparking.service;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.Snapshot;

import java.time.LocalDateTime;
import java.util.OptionalDouble;

/**
 * M7 - Service for occupancy statistics and the availability forecast.
 */
public interface AnalyticsService {

    /** Stores the current occupancy rate of the car park with its time. */
    void recordSnapshot(ParkingLot lot, LocalDateTime at);

    /** Returns the share of usable spots that are occupied or reserved, from 0.0 to 1.0 (F7.1). */
    double occupancyRate(ParkingLot lot);

    /** Forecast occupancy at an hour = average of the past snapshots taken at that hour (F7.3). */
    OptionalDouble forecast(int hour);

    /** Returns a suggested peak multiplier for an hour, based on the forecast (F7.4). */
    double suggestedMultiplier(int hour);

    /** Adds a past measure to the history (used for sample data). */
    void addHistory(Snapshot snapshot);
}
