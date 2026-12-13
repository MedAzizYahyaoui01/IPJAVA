package tn.epi.smartparking.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.SpotRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ParkingServiceImplTest {

    @Mock
    private SpotRepository spotRepository;

    @InjectMocks
    private ParkingServiceImpl parkingService;

    private ParkingSpot spot;

    @BeforeEach
    void init() {
        MockitoAnnotations.openMocks(this);
        spot = new ParkingSpot(1, "A", 3, SpotType.STANDARD);   // L1-A-03, FREE
    }

    @Test
    void findSpot_shouldThrow_whenSpotDoesNotExist() {
        // Arrange
        when(spotRepository.findById("L9-Z-99")).thenReturn(Optional.empty());

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> parkingService.findSpot("L9-Z-99"));
    }

    @Test
    void addSpot_shouldThrow_whenSpotAlreadyExists() {
        // Arrange
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> parkingService.addSpot(1, "A", 3, SpotType.ELECTRIC));
        verify(spotRepository, never()).save(any(ParkingSpot.class));
    }

    @Test
    void removeSpot_shouldThrow_whenSpotIsOccupied() {
        // Arrange
        spot.changeStatus(SpotStatus.OCCUPIED);
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> parkingService.removeSpot("L1-A-03"));
        verify(spotRepository, never()).deleteById(anyString());
    }

    @Test
    void changeStatus_shouldSaveTheSpot_whenMoveIsAllowed() {
        // Arrange: the id is typed in lower case
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));
        when(spotRepository.save(spot)).thenReturn(spot);

        // Act
        parkingService.changeStatus("l1-a-03", SpotStatus.OCCUPIED);

        // Assert
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.OCCUPIED);
        verify(spotRepository).save(spot);
    }

    @Test
    void findFreeSpots_shouldReturnOnlyFreeSpotsOfTheType() {
        // Arrange: L1-A-03 free standard, L1-A-04 occupied standard, L1-A-01 free disabled
        ParkingSpot occupied = new ParkingSpot(1, "A", 4, SpotType.STANDARD);
        occupied.changeStatus(SpotStatus.OCCUPIED);
        ParkingSpot disabled = new ParkingSpot(1, "A", 1, SpotType.DISABLED);
        when(spotRepository.findAll()).thenReturn(List.of(disabled, spot, occupied));

        // Act + Assert
        assertThat(parkingService.findFreeSpots(SpotType.STANDARD)).containsExactly(spot);
        assertThat(parkingService.findFreeSpots(null)).containsExactly(disabled, spot);
    }

    @Test
    void putOutOfService_shouldThrow_whenSpotIsReserved() {
        // Arrange: the agent must cancel the reservation first, so the driver is told
        spot.changeStatus(SpotStatus.RESERVED);
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> parkingService.putOutOfService("L1-A-03"));
        verify(spotRepository, never()).save(any(ParkingSpot.class));
    }

    @Test
    void putBackInService_shouldThrow_whenSpotIsOccupied() {
        // Arrange: OCCUPIED -> FREE is the sensor's job, not the agent's
        spot.changeStatus(SpotStatus.OCCUPIED);
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));

        // Act + Assert
        assertThrows(IllegalStateException.class, () -> parkingService.putBackInService("L1-A-03"));
        assertThat(spot.getStatus()).isEqualTo(SpotStatus.OCCUPIED);
    }

    @Test
    void putBackInService_shouldFreeTheSpot_whenSpotIsOutOfService() {
        // Arrange
        spot.changeStatus(SpotStatus.OUT_OF_SERVICE);
        when(spotRepository.findById("L1-A-03")).thenReturn(Optional.of(spot));
        when(spotRepository.save(spot)).thenReturn(spot);

        // Act
        ParkingSpot result = parkingService.putBackInService("L1-A-03");

        // Assert
        assertThat(result.getStatus()).isEqualTo(SpotStatus.FREE);
    }
}
