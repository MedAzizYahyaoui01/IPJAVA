package tn.epi.smartparking.service.impl;

import tn.epi.smartparking.model.ParkingSpot;
import tn.epi.smartparking.model.SpotStatus;
import tn.epi.smartparking.model.SpotType;
import tn.epi.smartparking.repository.SpotRepository;
import tn.epi.smartparking.service.ParkingService;

import java.util.List;

/**
 * Default implementation of {@link ParkingService}.
 */
public class ParkingServiceImpl implements ParkingService {

    private final SpotRepository spotRepository;

    public ParkingServiceImpl(SpotRepository spotRepository) {
        this.spotRepository = spotRepository;
    }

    @Override
    public List<ParkingSpot> findAllSpots() {
        return spotRepository.findAll();
    }

    @Override
    public ParkingSpot findSpot(String spotId) {
        if (spotId == null || spotId.isBlank()) {
            throw new IllegalArgumentException("Spot id is required");
        }
        String id = spotId.trim().toUpperCase();
        return spotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Spot not found: " + id));
    }

    @Override
    public long countSpots(SpotStatus status) {
        return findAllSpots().stream()
                .filter(spot -> spot.getStatus() == status)
                .count();
    }

    @Override
    public List<ParkingSpot> findFreeSpots(SpotType type) {
        return findAllSpots().stream()
                .filter(ParkingSpot::isFree)
                .filter(spot -> type == null || spot.getType() == type)
                .toList();
    }

    @Override
    public ParkingSpot addSpot(int level, String zone, int number, SpotType type) {
        ParkingSpot spot = new ParkingSpot(level, zone, number, type);   // checks the values
        spotRepository.findById(spot.getId()).ifPresent(existing -> {
            throw new IllegalArgumentException("Spot " + spot.getId() + " already exists.");
        });
        return spotRepository.save(spot);
    }

    @Override
    public void removeSpot(String spotId) {
        ParkingSpot spot = findSpot(spotId);
        if (spot.getStatus() == SpotStatus.RESERVED || spot.getStatus() == SpotStatus.OCCUPIED) {
            throw new IllegalStateException("Spot " + spot.getId() + " is " + spot.getStatus()
                    + ": only a FREE or OUT_OF_SERVICE spot can be removed.");
        }
        spotRepository.deleteById(spot.getId());
    }

    @Override
    public ParkingSpot changeStatus(String spotId, SpotStatus next) {
        ParkingSpot spot = findSpot(spotId);
        spot.changeStatus(next);             // throws if section 6.3 does not allow it
        return spotRepository.save(spot);    // with a database, this is where the new state is written
    }

    @Override
    public ParkingSpot putOutOfService(String spotId) {
        ParkingSpot spot = findSpot(spotId);
        if (spot.getStatus() == SpotStatus.RESERVED) {
            throw new IllegalStateException("Spot " + spot.getId() + " is RESERVED: cancel its reservation first");
        }
        return changeStatus(spot.getId(), SpotStatus.OUT_OF_SERVICE);
    }

    @Override
    public ParkingSpot putBackInService(String spotId) {
        ParkingSpot spot = findSpot(spotId);
        // OCCUPIED -> FREE is also allowed by 6.3, but that move belongs to the sensor, not to the agent
        if (spot.getStatus() != SpotStatus.OUT_OF_SERVICE) {
            throw new IllegalStateException("Spot " + spot.getId() + " is not out of service, it is "
                    + spot.getStatus());
        }
        return changeStatus(spot.getId(), SpotStatus.FREE);
    }
}
