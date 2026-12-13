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

    @Test
    void handle_shouldIgnoreCarEvents_whenSpotIsOutOfService() {
        // Arrange
        sensorService.handle(new SensorEvent.SensorFault("L1-A-04", now, "no signal"));

        // Act: the broken sensor still sends events
        boolean arrived = sensorService.handle(new SensorEvent.CarDetected("L1-A-04", now.plusMinutes(5)));
        boolean left = sensorService.handle(new SensorEvent.CarLeft("L1-A-04", now.plusMinutes(10)));

        // Assert: only an agent can open the spot again
        assertThat(arrived).isFalse();
        assertThat(left).isFalse();
        assertThat(statusOf("L1-A-04")).isEqualTo(SpotStatus.OUT_OF_SERVICE);
    }

    @Test
    void handle_shouldKeepTheReservation_whenSensorSaysCarLeftAReservedSpot() {
        // Arrange
        parkingService.changeStatus("L1-A-04", SpotStatus.RESERVED);

        // Act
        boolean applied = sensorService.handle(new SensorEvent.CarLeft("L1-A-04", now));

        // Assert
        assertThat(applied).isFalse();
        assertThat(statusOf("L1-A-04")).isEqualTo(SpotStatus.RESERVED);
    }

    @Test
    void handle_shouldAlertFullOnlyOnce_whenCarParkStaysFull() {
        // Arrange: both spots taken -> full
        sensorService.handle(new SensorEvent.CarDetected("L1-A-04", now));
        sensorService.handle(new SensorEvent.CarDetected("L2-B-01", now));

        // Act: still full after another event
        sensorService.handle(new SensorEvent.SensorFault("L1-A-04", now.plusMinutes(5), "no signal"));

        // Assert
        assertThat(fullAlerts()).isEqualTo(1);

        // Act: a spot is freed, then taken again -> full again, a new alert
        sensorService.handle(new SensorEvent.CarLeft("L2-B-01", now.plusMinutes(30)));
        sensorService.handle(new SensorEvent.CarDetected("L2-B-01", now.plusMinutes(40)));

        // Assert
        assertThat(fullAlerts()).isEqualTo(2);
    }

    @Test
    void handle_shouldAlertFullAgain_whenAnAgentReopenedASpotInBetween() {
        // Arrange: full, one spot closed by a fault (1 alert), then the agent reopens it
        sensorService.handle(new SensorEvent.CarDetected("L1-A-04", now));
        sensorService.handle(new SensorEvent.CarDetected("L2-B-01", now));
        parkingService.putOutOfService("L1-A-04");
        parkingService.putBackInService("L1-A-04");

        // Act: a car takes the reopened spot
        sensorService.handle(new SensorEvent.CarDetected("L1-A-04", now.plusMinutes(20)));

        // Assert
        assertThat(fullAlerts()).isEqualTo(2);
    }

    private long fullAlerts() {
        return notificationService.sent().stream().filter(m -> m.contains("FULL")).count();
    }

    private SpotStatus statusOf(String spotId) {
        return parkingService.findSpot(spotId).getStatus();
    }
}
