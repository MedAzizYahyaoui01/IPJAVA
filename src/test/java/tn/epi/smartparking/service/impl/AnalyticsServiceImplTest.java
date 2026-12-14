package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.model.Snapshot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.SessionRepository;
import tn.epi.smartparking.repository.impl.InMemorySessionRepository;
import tn.epi.smartparking.repository.impl.InMemorySpotRepository;
import tn.epi.smartparking.service.AnalyticsService;
import tn.epi.smartparking.service.ParkingService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AnalyticsServiceImplTest {

    private final LocalDate monday = LocalDate.of(2026, 10, 26);
    private ParkingService parkingService;
    private SessionRepository sessionRepository;
    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        // 4 spots in zone L1-A, 1 spot in zone L1-B
        parkingService = new ParkingServiceImpl(new InMemorySpotRepository());
        for (int number = 1; number <= 4; number++) {
            parkingService.addSpot(1, "A", number, SpotType.STANDARD);
        }
        parkingService.addSpot(1, "B", 1, SpotType.STANDARD);
        sessionRepository = new InMemorySessionRepository();
        analyticsService = new AnalyticsServiceImpl(parkingService, sessionRepository);
    }

    @Test
    void occupancyRate_shouldCountOccupiedAndReserved_andIgnoreOutOfService() {
        // Arrange: 1 occupied + 1 reserved, 1 out of service -> 2 used of 4 usable spots
        parkingService.changeStatus("L1-A-01", SpotStatus.OCCUPIED);
        parkingService.changeStatus("L1-A-02", SpotStatus.RESERVED);
        parkingService.putOutOfService("L1-B-01");

        // Act
        double rate = analyticsService.occupancyRate();

        // Assert
        assertThat(rate).isEqualTo(0.5);
    }

    @Test
    void occupancyByZone_shouldGiveOneRatePerZone() {
        // Arrange
        parkingService.changeStatus("L1-A-01", SpotStatus.OCCUPIED);
        parkingService.changeStatus("L1-B-01", SpotStatus.OCCUPIED);

        // Act
        Map<String, Double> rates = analyticsService.occupancyByZone();

        // Assert
        assertThat(rates).containsExactly(Map.entry("L1-A", 0.25), Map.entry("L1-B", 1.0));
    }

    @Test
    void forecast_shouldBeTheAverageOfThePastSnapshotsAtThatHour() {
        // Arrange: 90 % and 70 % at 9h on two days, 10 % at 3h
        analyticsService.addHistory(new Snapshot(monday.atTime(9, 0), 0.9));
        analyticsService.addHistory(new Snapshot(monday.plusDays(1).atTime(9, 0), 0.7));
        analyticsService.addHistory(new Snapshot(monday.atTime(3, 0), 0.1));

        // Act + Assert
        assertThat(analyticsService.forecast(9).getAsDouble()).isCloseTo(0.8, within(0.001));
        assertThat(analyticsService.forecast(15)).isEmpty();      // no data at 15h
    }

    @Test
    void suggestedMultiplier_shouldFollowTheForecast() {
        // Arrange
        analyticsService.addHistory(new Snapshot(monday.atTime(9, 0), 0.85));
        analyticsService.addHistory(new Snapshot(monday.atTime(12, 0), 0.65));
        analyticsService.addHistory(new Snapshot(monday.atTime(3, 0), 0.05));

        // Act + Assert
        assertThat(analyticsService.suggestedMultiplier(9)).isEqualTo(1.5);
        assertThat(analyticsService.suggestedMultiplier(12)).isEqualTo(1.2);
        assertThat(analyticsService.suggestedMultiplier(3)).isEqualTo(1.0);
        assertThat(analyticsService.suggestedMultiplier(15)).isEqualTo(1.0);   // no data
    }

    @Test
    void revenueBetween_shouldOnlyCountTheClosedStaysOfThePeriod() {
        // Arrange: paid on Monday, paid on Tuesday, and one car still inside
        LocalDateTime nine = monday.atTime(9, 0);
        sessionRepository.save(new ParkingSession.Active("T1", "111 TU 1111", "L1-A-01", nine, true)
                .close(nine.plusHours(2), 4.5, "card ****1234"));
        sessionRepository.save(new ParkingSession.Active("T2", "222 TU 2222", "L1-A-02", nine, true)
                .close(nine.plusDays(1), 15.0, "cash, change 5.00 TND"));
        sessionRepository.save(new ParkingSession.Active("T3", "333 TU 3333", "L1-A-03", nine, true));

        // Act + Assert
        assertThat(analyticsService.revenueBetween(monday, monday)).isEqualTo(4.5);
        assertThat(analyticsService.revenueBetween(monday, monday.plusDays(6))).isEqualTo(19.5);
        assertThat(analyticsService.totalRevenue()).isEqualTo(19.5);
    }

    @Test
    void revenueBetween_shouldThrow_whenTheFirstDayIsAfterTheLastDay() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> analyticsService.revenueBetween(monday.plusDays(1), monday));
    }
}
