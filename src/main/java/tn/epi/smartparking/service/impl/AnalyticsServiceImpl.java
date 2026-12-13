package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.Snapshot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.AnalyticsService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Default implementation of {@link AnalyticsService}. The history is kept in memory.
 */
public class AnalyticsServiceImpl implements AnalyticsService {

    private final List<Snapshot> history = new ArrayList<>();

    @Override
    public void recordSnapshot(ParkingLot lot, LocalDateTime at) {
        history.add(new Snapshot(at, occupancyRate(lot)));
    }

    @Override
    public double occupancyRate(ParkingLot lot) {
        long total = lot.allSpots().size() - lot.count(SpotStatus.OUT_OF_SERVICE);
        if (total == 0) return 0;
        long used = lot.count(SpotStatus.OCCUPIED) + lot.count(SpotStatus.RESERVED);
        return (double) used / total;
    }

    /** Simple and explainable; can later be replaced by a weighted model. */
    @Override
    public OptionalDouble forecast(int hour) {
        return history.stream()
                .filter(s -> s.at().getHour() == hour)
                .mapToDouble(Snapshot::occupancyRate)
                .average();
    }

    /** 1.5 when the forecast is 80 % or more, 1.2 from 60 %, otherwise 1.0. */
    @Override
    public double suggestedMultiplier(int hour) {
        double f = forecast(hour).orElse(0);
        return f >= 0.8 ? 1.5 : f >= 0.6 ? 1.2 : 1.0;
    }

    @Override
    public void addHistory(Snapshot snapshot) {
        history.add(snapshot);
    }
}
