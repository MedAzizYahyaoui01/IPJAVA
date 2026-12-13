package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.SensorEvent.CarDetected;
import tn.epi.smartparking.model.SensorEvent.CarLeft;
import tn.epi.smartparking.model.SensorEvent.SensorFault;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.service.SensorService;

/**
 * Default implementation of {@link SensorService}.
 */
public class SensorServiceImpl implements SensorService {

    private final ParkingService parkingService;
    private final ReservationService reservationService;
    private final NotificationService notificationService;
    private final AnalyticsService analyticsService;

    public SensorServiceImpl(ParkingService parkingService, ReservationService reservationService,
                             NotificationService notificationService, AnalyticsService analyticsService) {
        this.parkingService = parkingService;
        this.reservationService = reservationService;
        this.notificationService = notificationService;
        this.analyticsService = analyticsService;
    }

    @Override
    public boolean handle(SensorEvent event) {
        ParkingSpot spot = parkingService.findSpot(event.spotId());
        SpotStatus status = spot.getStatus();
        boolean wasFull = parkingService.countSpots(SpotStatus.FREE) == 0;

        // Java 21: pattern matching for switch, with "when" guards = the sensor rules of section 6.3
        boolean applied = switch (event) {
            case CarDetected c when status == SpotStatus.FREE || status == SpotStatus.RESERVED -> {
                if (status == SpotStatus.RESERVED) {
                    reservationService.useReservationOn(spot.getId());    // the driver has arrived
                }
                parkingService.changeStatus(spot.getId(), SpotStatus.OCCUPIED);
                yield true;
            }
            case CarLeft c when status == SpotStatus.OCCUPIED -> {
                parkingService.changeStatus(spot.getId(), SpotStatus.FREE);
                yield true;
            }
            case SensorFault(String spotId, var at, String reason) when status != SpotStatus.OUT_OF_SERVICE -> {
                if (status == SpotStatus.RESERVED) {
                    reservationService.cancelReservationOn(spot.getId(), reason);   // the driver is told
                }
                parkingService.putOutOfService(spot.getId());
                notificationService.alertAgents("Sensor fault on " + spot.getId() + ": " + reason);
                yield true;
            }
            // Everything else is ignored: a closed spot, a "car left" on a reserved spot,
            // or a sensor that sends the same thing twice
            default -> false;
        };
        if (!applied) {
            return false;
        }

        analyticsService.recordSnapshot(event.at());

        // F8.2: alert when this event took the last free spot, not after every event while full
        if (!wasFull && parkingService.countSpots(SpotStatus.FREE) == 0) {
            notificationService.alertAgents("Car park FULL");
        }
        return true;
    }
}
