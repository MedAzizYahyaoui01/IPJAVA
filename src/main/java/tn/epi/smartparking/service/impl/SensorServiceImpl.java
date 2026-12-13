package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingLot;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.SensorEvent.CarDetected;
import tn.epi.smartparking.model.SensorEvent.CarLeft;
import tn.epi.smartparking.model.SensorEvent.SensorFault;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.SensorService;

/**
 * Default implementation of {@link SensorService}.
 */
public class SensorServiceImpl implements SensorService {

    private final ParkingLot lot;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;

    public SensorServiceImpl(ParkingLot lot, NotificationService notificationService,
                             AnalyticsService analyticsService) {
        this.lot = lot;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
    }

    @Override
    public void handle(SensorEvent event) {
        // Java 21: pattern matching for switch + record patterns
        switch (event) {
            case CarDetected(String spotId, var at) ->
                    lot.findSpot(spotId).ifPresent(s -> s.setStatus(SpotStatus.OCCUPIED));
            case CarLeft(String spotId, var at) ->
                    lot.findSpot(spotId).ifPresent(s -> s.setStatus(SpotStatus.FREE));
            case SensorFault(String spotId, var at, String reason) -> {
                lot.putOutOfService(spotId);
                notificationService.alertAgents("Sensor fault on " + spotId + ": " + reason);
            }
        }
        analyticsService.recordSnapshot(lot, event.at());

        if (lot.count(SpotStatus.FREE) == 0) {
            notificationService.alertAgents("Car park FULL");
        }
    }
}
