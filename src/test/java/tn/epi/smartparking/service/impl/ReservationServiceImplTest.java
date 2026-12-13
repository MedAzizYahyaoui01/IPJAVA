package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.Reservation;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.impl.InMemorySpotRepository;
import tn.epi.smartparking.service.ParkingService;
import tn.epi.smartparking.service.ReservationService;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReservationServiceImplTest {

    private final LocalDateTime nine = LocalDateTime.of(2026, 10, 26, 9, 0);
    private ParkingService parkingService;
    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        parkingService = new ParkingServiceImpl(new InMemorySpotRepository());
        parkingService.addSpot(1, "A", 3, SpotType.STANDARD);
        reservationService = new ReservationServiceImpl(parkingService, new NotificationServiceImpl());
    }

    @Test
    void reserve_shouldMarkSpotReserved_whenSpotIsFree() {
        // Act
        reservationService.reserve("d@x.tn", "123 TU 1", "L1-A-03", nine, nine.plusHours(2));

        // Assert
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.RESERVED);
    }

    @Test
    void reserve_shouldThrow_whenSpotIsAlreadyReserved() {
        // Arrange
        reservationService.reserve("d@x.tn", "123 TU 1", "L1-A-03", nine, nine.plusHours(2));

        // Act + Assert
        assertThrows(IllegalStateException.class,
                () -> reservationService.reserve("e@x.tn", "456 TU 2", "L1-A-03", nine, nine.plusHours(1)));
    }

    @Test
    void expireOverdue_shouldFreeSpot_whenDriverDoesNotComeWithin15Minutes() {
        // Arrange
        reservationService.reserve("d@x.tn", "123 TU 1", "L1-A-03", nine, nine.plusHours(2));

        // Act
        int expiredAt0910 = reservationService.expireOverdue(nine.plusMinutes(10));
        int expiredAt0916 = reservationService.expireOverdue(nine.plusMinutes(16));

        // Assert
        assertThat(expiredAt0910).isEqualTo(0);
        assertThat(expiredAt0916).isEqualTo(1);
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
    }

    @Test
    void cancel_shouldFreeSpot_whenReservationExists() {
        // Arrange
        Reservation reservation = reservationService.reserve("d@x.tn", "123 TU 1", "L1-A-03",
                nine, nine.plusHours(2));

        // Act
        reservationService.cancel(reservation.id());

        // Assert
        assertThat(statusOf("L1-A-03")).isEqualTo(SpotStatus.FREE);
    }

    private SpotStatus statusOf(String spotId) {
        return parkingService.findSpot(spotId).getStatus();
    }
}
