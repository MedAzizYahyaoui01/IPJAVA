package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.Money;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.Snapshot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.repository.SessionRepository;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.ParkingService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

/**
 * Default implementation of {@link AnalyticsService}. The occupancy history is kept in memory;
 * the revenue comes from the closed sessions (they are the payment records).
 */
public class AnalyticsServiceImpl implements AnalyticsService {

    private final ParkingService parkingService;
    private final SessionRepository sessionRepository;
    private final List<Snapshot> history = new ArrayList<>();

    public AnalyticsServiceImpl(ParkingService parkingService, SessionRepository sessionRepository) {
        this.parkingService = parkingService;
        this.sessionRepository = sessionRepository;
    }

    @Override
    public void recordSnapshot(LocalDateTime at) {
        history.add(new Snapshot(at, occupancyRate()));
    }

    @Override
    public void addHistory(Snapshot snapshot) {
        history.add(snapshot);
    }

    @Override
    public double occupancyRate() {
        return rateOf(parkingService.findAllSpots());
    }

    @Override
    public Map<String, Double> occupancyByZone() {
        // First the spots of each zone, then one rate per zone. LinkedHashMap keeps the order of the map.
        Map<String, List<ParkingSpot>> spotsByZone = new LinkedHashMap<>();
        for (ParkingSpot spot : parkingService.findAllSpots()) {
            String zone = spot.getZoneId();
            if (!spotsByZone.containsKey(zone)) {
                spotsByZone.put(zone, new ArrayList<>());
            }
            spotsByZone.get(zone).add(spot);
        }
        Map<String, Double> rates = new LinkedHashMap<>();
        spotsByZone.forEach((zone, spots) -> rates.put(zone, rateOf(spots)));
        return rates;
    }

    /** Simple and explainable: the average of what happened at that hour on the past days. */
    @Override
    public OptionalDouble forecast(int hour) {
        return history.stream()
                .filter(s -> s.at().getHour() == hour)
                .mapToDouble(Snapshot::occupancyRate)
                .average();
    }

    @Override
    public double suggestedMultiplier(int hour) {
        double expected = forecast(hour).orElse(0);
        if (expected >= 0.8) {
            return 1.5;
        }
        if (expected >= 0.6) {
            return 1.2;
        }
        return 1.0;
    }

    @Override
    public double revenueBetween(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The first day " + from + " is after the last day " + to);
        }
        double total = 0;
        for (ParkingSession session : sessionRepository.findAll()) {
            // Only the closed sessions were paid
            if (session instanceof ParkingSession.Closed closed) {
                LocalDate day = closed.exit().toLocalDate();
                if (!day.isBefore(from) && !day.isAfter(to)) {
                    total += closed.fee();
                }
            }
        }
        return Money.round(total);
    }

    @Override
    public double totalRevenue() {
        return revenueBetween(LocalDate.MIN, LocalDate.MAX);
    }

    /** (OCCUPIED + RESERVED) / (spots - OUT_OF_SERVICE). */
    private double rateOf(List<ParkingSpot> spots) {
        long usable = 0;
        long used = 0;
        for (ParkingSpot spot : spots) {
            if (spot.getStatus() != SpotStatus.OUT_OF_SERVICE) {
                usable++;
            }
            if (spot.getStatus() == SpotStatus.OCCUPIED || spot.getStatus() == SpotStatus.RESERVED) {
                used++;
            }
        }
        return usable == 0 ? 0 : (double) used / usable;
    }
}
