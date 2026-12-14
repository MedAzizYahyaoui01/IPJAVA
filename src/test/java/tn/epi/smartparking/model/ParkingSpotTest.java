package tn.epi.smartparking.model;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ParkingSpotTest {

    @Test
    void constructor_shouldBuildTheId_fromLevelZoneAndNumber() {
        // Act
        ParkingSpot spot = new ParkingSpot(1, "a", 3, SpotType.STANDARD);

        // Assert
        assertThat(spot.getId()).isEqualTo("L1-A-03");
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.FREE);
    }

    @Test
    void constructor_shouldThrow_whenZoneIsNotOneLetter() {
        assertThrows(IllegalArgumentException.class, () -> new ParkingSpot(1, "AB", 3, SpotType.STANDARD));
    }

    @Test
    void changeStatus_shouldThrowAndKeepTheState_whenMoveIsNotAllowed() {
        // Arrange
        ParkingSpot spot = new ParkingSpot(1, "A", 3, SpotType.STANDARD);
        spot.changeStatus(SpotStatus.OUT_OF_SERVICE);

        // Act + Assert: a closed spot cannot become occupied
        assertThrows(IllegalStateException.class, () -> spot.changeStatus(SpotStatus.OCCUPIED));
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.OUT_OF_SERVICE);
    }
}
