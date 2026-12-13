package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.SensorEvent;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.impl.InMemorySpotRepository;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.SensorService;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class SensorServiceImplTest {

    private final LocalDateTime now = LocalDateTime.of(2026, 10, 26, 10, 0);
    private ParkingService parkingService;
    private NotificationService notificationService;
    private SensorService sensorService;

    @BeforeEach
    void setUp() {
        parkingService = new ParkingServiceImpl(new InMemorySpotRepository());
        parkingService.addSpot(1, "A", 4, SpotType.STANDARD);
        parkingService.addSpot(2, "B", 1, SpotType.DISABLED);
        notificationService = new NotificationServiceImpl();
        sensorService = new SensorServiceImpl(parkingService, notificationService,
                new AnalyticsServiceImpl(parkingService));
    }

    @Test
    void handle_shouldMarkSpotOccupiedThenFree_whenCarArrivesThenLeaves() {
        // Act + Assert: car arrives
        sensorService.handle(new SensorEvent.CarDetected("L1-A-04", now));
        assertThat(statusOf("L1-A-04")).isEqualTo(SpotStatus.OCCUPIED);

        // Act + Assert: car leaves one hour later
        sensorService.handle(new SensorEvent.CarLeft("L1-A-04", now.plusHours(1)));
        assertThat(statusOf("L1-A-04")).isEqualTo(SpotStatus.FREE);
    }

    @Test
    void handle_shouldPutSpotOutOfServiceAndAlertAgents_whenSensorFails() {
        // Act
        sensorService.handle(new SensorEvent.SensorFault("L2-B-01", now, "no signal"));

        // Assert
        assertThat(statusOf("L2-B-01")).isEqualTo(SpotStatus.OUT_OF_SERVICE);
        assertThat(notificationService.sent()).anyMatch(m -> m.contains("Sensor fault"));
    }

    private SpotStatus statusOf(String spotId) {
        return parkingService.findSpot(spotId).getStatus();
    }
}
