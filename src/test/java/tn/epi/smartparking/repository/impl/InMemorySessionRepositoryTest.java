package tn.epi.smartparking.repository.impl;

import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.ParkingSession;
import tn.epi.smartparking.repository.SessionRepository;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class InMemorySessionRepositoryTest {

    @Test
    void findActiveByPlate_shouldBeEmpty_whenTheSessionWasClosed() {
        // Arrange
        SessionRepository sessionRepository = new InMemorySessionRepository();
        LocalDateTime nine = LocalDateTime.of(2026, 10, 26, 9, 0);
        ParkingSession.Active active = new ParkingSession.Active("T1", "999 TU 1111", "L1-A-04", nine, true);
        sessionRepository.save(active);

        // Act: same ticket id, so the Closed session replaces the Active one
        sessionRepository.save(active.close(nine.plusHours(2), 4.5, "Paid 4.50 TND by card ****1234"));

        // Assert
        assertThat(sessionRepository.findActiveByPlate("999 TU 1111")).isEmpty();
        assertThat(sessionRepository.findAll()).hasSize(1);
    }
}
