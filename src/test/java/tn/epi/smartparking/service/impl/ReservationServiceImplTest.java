package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.Role;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.model.User;
import tn.epi.smartparking.repository.impl.InMemoryReservationRepository;
import tn.epi.smartparking.repository.impl.InMemorySpotRepository;
import tn.epi.smartparking.service.NotificationService;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;
import tn.epi.smartparking.simulation.SimulatedClock;

import java.time.LocalDateTime;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservationServiceImplTest {

    private final LocalDateTime eight = LocalDateTime.of(2026, 10, 26, 8, 0);    // "now" in the tests
    private final LocalDateTime nine = eight.plusHours(1);
    private final User lina = new User(1L, "Lina", "Haddad", "lina@mail.tn", "", "pw", Role.DRIVER,
            Set.of("456 TU 7890"));
    private final User sami = new User(2L, "Sami", "Ben Salah", "sami@mail.tn", "", "pw", Role.DRIVER,
            Set.of("123 TU 4567"));
    private final User agent = new User(3L, "Amira", "Trabelsi", "agent@smartpark.tn", "", "pw", Role.AGENT,
            Set.of());

    private ParkingService parkingService;
    private NotificationService notificationService;
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        parkingService = new ParkingServiceImpl(new InMemorySpotRepository());
        parkingService.addSpot(1, "A", 3, SpotType.STANDARD);
        notificationService = new NotificationServiceImpl(new SimulatedClock(eight));
        reservationService = new ReservationServiceImpl(new InMemoryReservationRepository(), parkingService,
                notificationService);
    }

    @Test
    void reserve_shouldMarkSpotReserved_whenSpotIsFree() {
        // Act
        Reservation reservation = reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Assert
        assertThat(reservation.id()).isEqualTo(1L);
        assertThat(reservation.heldUntil()).isEqualTo(nine.plusMinutes(15));
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.RESERVED);
    }

    @Test
    void reserve_shouldSendTheConfirmationToTheDriver() {
        // Act
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Assert
        assertThat(notificationService.findMessagesOf("lina@mail.tn")).singleElement()
                .satisfies(n -> assertThat(n.text()).isEqualTo("Reservation #1: spot L1-A-03 at 09:00, held until 09:15"));
    }

    @Test
    void reserve_shouldThrow_whenSpotIsAlreadyReserved() {
        // Arrange
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act + Assert
        assertThrows(IllegalStateException.class,
                () -> reservationService.reserve(sami, "123 TU 4567", "L1-A-03", nine, eight));
    }

    @Test
    void reserve_shouldThrow_whenPlateIsNotTheDriversOwn() {
        assertThrows(IllegalArgumentException.class,
                () -> reservationService.reserve(lina, "123 TU 4567", "L1-A-03", nine, eight));
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
    }

    @Test
    void reserve_shouldThrow_whenStartIsPast() {
        assertThrows(IllegalArgumentException.class,
                () -> reservationService.reserve(lina, "456 TU 7890", "L1-A-03", eight.minusHours(1), eight));
    }

    @Test
    void expireOverdue_shouldFreeSpotAndTellDriver_whenDriverDoesNotComeWithin15Minutes() {
        // Arrange
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act
        int expiredAt0915 = reservationService.expireOverdue(nine.plusMinutes(15));
        int expiredAt0916 = reservationService.expireOverdue(nine.plusMinutes(16));

        // Assert
        assertThat(expiredAt0915).isEqualTo(0);
        assertThat(expiredAt0916).isEqualTo(1);
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
        assertThat(notificationService.findMessagesOf("lina@mail.tn")).anyMatch(n -> n.text().contains("expired"));
    }

    @Test
    void expireOverdue_shouldLeaveTheSpot_whenTheCarArrivedOnIt() {
        // Arrange: what the sensor does when the car parks on its reserved spot (bug 4)
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);
        reservationService.useReservationOn("L1-A-03");
        parkingService.changeStatus("L1-A-03", SpotStatus.OCCUPIED);

        // Act
        int expired = reservationService.expireOverdue(nine.plusMinutes(30));

        // Assert: the reservation is over, the car stays on its spot
        assertThat(expired).isEqualTo(0);
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.OCCUPIED);
        assertThat(reservationService.findAllReservations()).isEmpty();
    }

    @Test
    void findReservationForArrival_shouldOnlyFindIt_from15MinutesBeforeTo15MinutesAfterTheStart() {
        // Arrange
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act + Assert: a car that comes much earlier gets a normal spot (bug 4)
        assertThat(reservationService.findReservationForArrival("456 TU 7890", nine.minusMinutes(30))).isEmpty();
        assertThat(reservationService.findReservationForArrival("456 tu 7890", nine.minusMinutes(15))).isPresent();
        assertThat(reservationService.findReservationForArrival("456 TU 7890", nine.plusMinutes(15))).isPresent();
        assertThat(reservationService.findReservationForArrival("456 TU 7890", nine.plusMinutes(16))).isEmpty();
    }

    @Test
    void sendReminders_shouldRemindOnlyOnce_whenCalledEveryMinute() {
        // Arrange
        reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act: the scheduler runs every minute from 08:44 to 08:59
        for (int minute = 44; minute <= 59; minute++) {
            reservationService.sendReminders(eight.withMinute(minute));
        }

        // Assert
        assertThat(notificationService.findMessagesOf("lina@mail.tn")).filteredOn(n -> n.text().contains("Reminder")).hasSize(1);
    }

    @Test
    void cancel_shouldFreeSpot_whenDriverCancelsOwnReservation() {
        // Arrange
        Reservation reservation = reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act
        reservationService.cancel(reservation.id(), lina);

        // Assert
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
    }

    @Test
    void cancel_shouldRefuseAnotherDriver_butAllowAnAgent() {
        // Arrange
        Reservation reservation = reservationService.reserve(lina, "456 TU 7890", "L1-A-03", nine, eight);

        // Act + Assert: Sami cannot cancel Lina's reservation
        assertThrows(IllegalArgumentException.class, () -> reservationService.cancel(reservation.id(), sami));
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.RESERVED);

        // Act + Assert: an agent can, and Lina is told
        reservationService.cancel(reservation.id(), agent);
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
        assertThat(notificationService.findMessagesOf("lina@mail.tn")).anyMatch(n -> n.text().contains("is cancelled"));
    }

    private SpotStatus statusOf(String spotId) {
        return parkingService.findSpot(spotId).getStatus();
    }
}
