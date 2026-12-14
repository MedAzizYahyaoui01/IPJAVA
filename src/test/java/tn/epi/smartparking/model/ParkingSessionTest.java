package tn.epi.smartparking.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class ParkingSessionTest {

    @Test
    void invoice_shouldShowTheTicketTheStayAndTheAmount() {
        // Arrange
        LocalDateTime entry = LocalDateTime.of(2026, 10, 26, 9, 10);
        ParkingSession.Active active = new ParkingSession.Active("T2", "999 TU 1111", "L1-A-04", entry, true);

        // Act
        String invoice = active.close(entry.plusMinutes(150), 5.25, "cash, change 4.75 TND").invoice();

        // Assert
        assertThat(invoice)
                .contains("INVOICE T2")
                .contains("999 TU 1111")
                .contains("(2 h 30 min)")
                .contains("Amount:   5.25 TND")
                .contains("Paid by:  cash, change 4.75 TND");
    }
}
