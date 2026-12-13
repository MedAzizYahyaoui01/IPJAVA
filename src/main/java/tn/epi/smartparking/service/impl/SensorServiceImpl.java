package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.SensorEvent.CarDetected;
import tn.epi.smartparking.model.SensorEvent.CarLeft;
import tn.epi.smartparking.model.SensorEvent.SensorFault;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.SensorService;

/**
 * Default implementation of {@link SensorService}.
 */
public class SensorServiceImpl implements SensorService {

    private final ParkingService parkingService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;

    public SensorServiceImpl(ParkingService parkingService, NotificationService notificationService,
                             AnalyticsService analyticsService) {
        this.parkingService = parkingService;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
    }

    @Override
    public void handle(SensorEvent event) {
        // Java 21: pattern matching for switch + record patterns
        switch (event) {
            case CarDetected(String spotId, var at) -> parkingService.changeStatus(spotId, SpotStatus.OCCUPIED);
            case CarLeft(String spotId, var at) -> parkingService.changeStatus(spotId, SpotStatus.FREE);
            case SensorFault(String spotId, var at, String reason) -> {
                parkingService.putOutOfService(spotId);
                notificationService.alertAgents("Sensor fault on " + spotId + ": " + reason);
            }
        }
        analyticsService.recordSnapshot(event.at());

        if (parkingService.countSpots(SpotStatus.FREE) == 0) {
            notificationService.alertAgents("Car park FULL");
        }
    }
}
