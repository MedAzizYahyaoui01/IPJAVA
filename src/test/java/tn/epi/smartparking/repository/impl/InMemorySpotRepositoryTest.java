package tn.epi.smartparking.repository.impl;

import org.junit.jupiter.api.Test;
import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.SpotRepository;

import static org.assertj.core.api.Assertions.assertThat;

class InMemorySpotRepositoryTest {

    @Test
    void findAll_shouldReturnSpotsSortedById_whenAddedInAnyOrder() {
        // Arrange
        SpotRepository spotRepository = new InMemorySpotRepository();
        spotRepository.save(new ParkingSpot(2, "A", 1, SpotType.STANDARD));
        spotRepository.save(new ParkingSpot(1, "B", 2, SpotType.STANDARD));
        spotRepository.save(new ParkingSpot(1, "A", 10, SpotType.STANDARD));
        spotRepository.save(new ParkingSpot(1, "A", 2, SpotType.STANDARD));

        // Act + Assert
        assertThat(spotRepository.findAll())
                .extracting(ParkingSpot::getId)
                .containsExactly("L1-A-02", "L1-A-10", "L1-B-02", "L2-A-01");
    }
}
